package co.karyasetu.service.impl;

import co.karyasetu.dto.request.BookingCreateRequest;
import co.karyasetu.dto.request.BookingStatusUpdateRequest;
import co.karyasetu.dto.response.BookingResponse;
import co.karyasetu.exception.BadRequestException;
import co.karyasetu.exception.ForbiddenException;
import co.karyasetu.exception.NotFoundException;
import co.karyasetu.exception.UnauthorizedException;
import co.karyasetu.mapper.BookingMapper;
import co.karyasetu.model.Booking;
import co.karyasetu.model.LabourProfile;
import co.karyasetu.model.Notification;
import co.karyasetu.model.UserAccount;
import co.karyasetu.model.enums.BookingStatus;
import co.karyasetu.model.enums.UserRole;
import co.karyasetu.repository.BookingRepository;
import co.karyasetu.repository.LabourProfileRepository;
import co.karyasetu.repository.NotificationRepository;
import co.karyasetu.repository.UserRepository;
import co.karyasetu.service.BookingService;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final LabourProfileRepository labourProfileRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;
    private final BookingMapper bookingMapper;

    @Override
    @Transactional
    public BookingResponse createBooking(UserAccount customer, BookingCreateRequest request) {
        if (customer == null) {
            throw new UnauthorizedException("Booking create karne ke liye login zaroori hai");
        }

        UserAccount labourUser = userRepository.findById(request.getLabourId())
            .orElseThrow(() -> new NotFoundException("Selected kaarigar nahi mila"));

        LabourProfile profile = labourProfileRepository.findByUserId(labourUser.getId())
            .orElse(null);

        int visitCharge = profile != null ? profile.getVisitCharge() : 100;
        int labourRate;
        String sType = request.getServiceType() != null ? request.getServiceType().toUpperCase() : "VISIT";

        if ("HALF_DAY".equals(sType)) {
            labourRate = profile != null ? profile.getHalfDayRate() : 350;
        } else if ("FULL_DAY".equals(sType)) {
            labourRate = profile != null ? profile.getDailyRate() : 600;
        } else {
            labourRate = visitCharge;
        }

        int platformFee = Math.max(20, (int) Math.round(labourRate * 0.05));
        int totalAmount = labourRate + platformFee;

        String bookingNumber = "KS-" + System.currentTimeMillis() % 1000000;

        Booking booking = Booking.builder()
            .bookingNumber(bookingNumber)
            .customer(customer)
            .labour(labourUser)
            .categoryId(request.getCategoryId() != null ? request.getCategoryId() : (profile != null ? profile.getCategoryId() : "general"))
            .serviceType(sType)
            .scheduledDate(request.getScheduledDate())
            .timeSlot(request.getTimeSlot() != null ? request.getTimeSlot() : "Morning (9 AM - 12 PM)")
            .serviceAddress(request.getServiceAddress())
            .city(request.getCity() != null ? request.getCity() : (profile != null ? profile.getCity() : "Indore"))
            .pincode(request.getPincode())
            .customerPhone(request.getCustomerPhone() != null ? request.getCustomerPhone() : "")
            .customerName(request.getCustomerName() != null ? request.getCustomerName() : customer.getFullName())
            .problemDescription(request.getProblemDescription())
            .status(BookingStatus.REQUESTED)
            .visitCharge(visitCharge)
            .labourRate(labourRate)
            .platformFee(platformFee)
            .totalAmount(totalAmount)
            .paid(false)
            .build();

        Booking saved = bookingRepository.save(booking);

        // Notify labourer of new job request
        notificationRepository.save(Notification.builder()
            .user(labourUser)
            .title("Naya Kaam Request Aaya! (#" + bookingNumber + ")")
            .message("Customer " + booking.getCustomerName() + " ne aapko " + booking.getCategoryId() + " kaam ke liye request bheji hai.")
            .type("BOOKING")
            .linkUrl("/bookings")
            .build());

        log.info("New booking created: id={} number={} customerId={} labourId={}", saved.getId(), bookingNumber, customer.getId(), labourUser.getId());
        return bookingMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public BookingResponse getBookingById(UserAccount user, Long bookingId) {
        if (user == null) throw new UnauthorizedException("Login zaroori hai");
        Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new NotFoundException("Booking nahi mili"));

        if (!booking.getCustomer().getId().equals(user.getId()) &&
            !booking.getLabour().getId().equals(user.getId()) &&
            user.getRole() != UserRole.ADMIN) {
            throw new ForbiddenException("Aapko is booking ko dekhne ki anumati nahi hai");
        }

        return bookingMapper.toResponse(booking);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponse> getMyBookings(UserAccount user) {
        if (user == null) throw new UnauthorizedException("Login zaroori hai");

        List<Booking> list;
        if (user.getRole() == UserRole.LABOUR) {
            list = bookingRepository.findByLabourIdOrderByCreatedAtDesc(user.getId());
        } else if (user.getRole() == UserRole.ADMIN) {
            list = bookingRepository.findAll();
        } else {
            list = bookingRepository.findByCustomerIdOrderByCreatedAtDesc(user.getId());
        }

        return list.stream().map(bookingMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public BookingResponse updateBookingStatus(UserAccount user, Long bookingId, BookingStatusUpdateRequest request) {
        if (user == null) throw new UnauthorizedException("Login zaroori hai");
        Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new NotFoundException("Booking nahi mili"));

        BookingStatus newStatus = BookingStatus.fromString(request.getStatus());
        BookingStatus oldStatus = booking.getStatus();

        // Permissions check
        if (user.getRole() != UserRole.ADMIN &&
            !booking.getLabour().getId().equals(user.getId()) &&
            !booking.getCustomer().getId().equals(user.getId())) {
            throw new ForbiddenException("Aap booking status update nahi kar sakte");
        }

        booking.setStatus(newStatus);
        if (newStatus == BookingStatus.COMPLETED) {
            // Update jobs done count for labour
            labourProfileRepository.findByUserId(booking.getLabour().getId()).ifPresent(p -> {
                p.setJobsDone(p.getJobsDone() + 1);
                labourProfileRepository.save(p);
            });
        }

        Booking saved = bookingRepository.save(booking);

        // Notify customer or worker
        UserAccount notifyTarget = user.getId().equals(booking.getCustomer().getId()) ? booking.getLabour() : booking.getCustomer();
        notificationRepository.save(Notification.builder()
            .user(notifyTarget)
            .title("Booking Status Update: " + newStatus)
            .message("Booking #" + booking.getBookingNumber() + " ka status ab " + newStatus + " ho gaya hai.")
            .type("BOOKING")
            .linkUrl("/bookings")
            .build());

        log.info("Booking {} status changed from {} to {}", bookingId, oldStatus, newStatus);
        return bookingMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public BookingResponse cancelBooking(UserAccount user, Long bookingId, String reason) {
        if (user == null) throw new UnauthorizedException("Login zaroori hai");
        Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new NotFoundException("Booking nahi mili"));

        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancellationReason(reason != null ? reason : "User dwara cancel kiya gaya");
        booking.setCancelledBy(user.getEmail());

        Booking saved = bookingRepository.save(booking);
        return bookingMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponse> getAllBookingsAdmin() {
        return bookingRepository.findAll().stream()
            .map(bookingMapper::toResponse)
            .toList();
    }
}
