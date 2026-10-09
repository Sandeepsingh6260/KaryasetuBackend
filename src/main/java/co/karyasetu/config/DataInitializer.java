package co.karyasetu.config;

import co.karyasetu.model.*;
import co.karyasetu.model.enums.*;
import co.karyasetu.repository.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final LabourProfileRepository profileRepository;
    private final KycDocRepository kycDocRepository;
    private final CategoryRepository categoryRepository;
    private final ServiceRepository serviceRepository;
    private final AddressRepository addressRepository;
    private final LabourAvailabilityRepository availabilityRepository;
    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;
    private final ReviewRepository reviewRepository;
    private final WalletRepository walletRepository;
    private final NotificationRepository notificationRepository;
    private final PlatformConfigRepository configRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Database already initialized. Skipping seed.");
            return;
        }

        log.info("Seeding enterprise marketplace data for KaryaSetu...");

        String defaultPass = passwordEncoder.encode("password123");
        String adminPass = passwordEncoder.encode("admin123");

        // 1. Platform Config
        configRepository.save(PlatformConfig.builder()
                .configKey("PLATFORM_FEE_PERCENT")
                .configValue("5")
                .description("Platform commission percentage per completed booking")
                .build());
        configRepository.save(PlatformConfig.builder()
                .configKey("MIN_VISIT_CHARGE")
                .configValue("100")
                .description("Minimum standard inspection/visit fee in INR")
                .build());
        configRepository.save(PlatformConfig.builder()
                .configKey("ACTIVE_CITIES")
                .configValue("Indore,Bhopal,Ujjain,Dewas,Jabalpur")
                .description("Active cities for KaryaSetu operations")
                .build());

        // 2. Master Categories
        Category catElec = categoryRepository.save(Category.builder()
                .slug("electrician")
                .nameEn("Electrician")
                .nameHi("बिजली मिस्त्री")
                .icon("Zap")
                .description("Wiring, MCB switches, Inverter setup, Light fittings & Short-circuit repairs")
                .minDailyRate(500).maxDailyRate(900).suggestedVisitCharge(120).displayOrder(1).active(true).build());

        Category catPlumb = categoryRepository.save(Category.builder()
                .slug("plumber")
                .nameEn("Plumber")
                .nameHi("नलसाज़ / प्लंबर")
                .icon("Wrench")
                .description("Pipe leak detection, Tap installation, Overhead water tank & Bathroom fixtures")
                .minDailyRate(550).maxDailyRate(950).suggestedVisitCharge(150).displayOrder(2).active(true).build());

        Category catCarp = categoryRepository.save(Category.builder()
                .slug("carpenter")
                .nameEn("Carpenter")
                .nameHi("बढ़ई / कारपेंटर")
                .icon("Hammer")
                .description("Custom furniture repair, Door locks, Modular wardrobe hinges & Wood polish")
                .minDailyRate(600).maxDailyRate(1100).suggestedVisitCharge(150).displayOrder(3).active(true).build());

        Category catPaint = categoryRepository.save(Category.builder()
                .slug("painter")
                .nameEn("Painter")
                .nameHi("पेंटर / रंगाई")
                .icon("Paintbrush")
                .description("Interior/Exterior wall painting, Waterproofing, Putty & Decorative textures")
                .minDailyRate(500).maxDailyRate(850).suggestedVisitCharge(100).displayOrder(4).active(true).build());

        Category catMason = categoryRepository.save(Category.builder()
                .slug("mason")
                .nameEn("Mason / Civil Work")
                .nameHi("राजमिस्त्री")
                .icon("Layers")
                .description("Wall plaster, Floor tile fitting, Bricklaying & Concrete structural repair")
                .minDailyRate(700).maxDailyRate(1200).suggestedVisitCharge(150).displayOrder(5).active(true).build());

        Category catAc = categoryRepository.save(Category.builder()
                .slug("ac_technician")
                .nameEn("AC & Appliance Tech")
                .nameHi("एसी व उपकरण मैकेनिक")
                .icon("Cpu")
                .description("AC deep jet cleaning, Gas refilling, Washing machine & Refrigerator repair")
                .minDailyRate(600).maxDailyRate(1200).suggestedVisitCharge(200).displayOrder(6).active(true).build());

        // 3. Sub-Services Catalog (Urban Company Model)
        serviceRepository.saveAll(List.of(
            Service.builder().category(catElec).name("Switchboard & Socket Repair").description("Replacement of switches, sockets, or repairing burnt wiring").basePrice(149).priceType("FIXED").unit("per point").sortOrder(1).active(true).build(),
            Service.builder().category(catElec).name("Inverter & Battery Installation").description("Dual battery inverter wiring, setup, and safety testing").basePrice(499).priceType("FIXED").unit("per installation").sortOrder(2).active(true).build(),
            Service.builder().category(catElec).name("Full Day Electrician on Demand").description("8 hours of dedicated electrical installation & renovation work").basePrice(650).priceType("DAILY").unit("8 hours").sortOrder(3).active(true).build(),

            Service.builder().category(catPlumb).name("Tap & Mixer Repair/Replace").description("Fixing dripping taps, angle valves, or mixer replacement").basePrice(199).priceType("FIXED").unit("per tap").sortOrder(1).active(true).build(),
            Service.builder().category(catPlumb).name("Water Tank Deep Cleaning").description("4-stage mechanical and antibacterial overhead tank cleaning").basePrice(799).priceType("FIXED").unit("up to 1000L").sortOrder(2).active(true).build(),
            Service.builder().category(catPlumb).name("Full Day Plumber on Demand").description("8 hours of comprehensive piping, drainage & sanitary setup").basePrice(700).priceType("DAILY").unit("8 hours").sortOrder(3).active(true).build(),

            Service.builder().category(catCarp).name("Door Lock & Handle Fitting").description("Godrej/Yale mortise lock installation and alignment").basePrice(299).priceType("FIXED").unit("per lock").sortOrder(1).active(true).build(),
            Service.builder().category(catCarp).name("Modular Hinge & Drawer Repair").description("Hydraulic soft-close hinge replacement and drawer track fixing").basePrice(249).priceType("FIXED").unit("per unit").sortOrder(2).active(true).build(),

            Service.builder().category(catAc).name("AC Deep Jet Cleaning").description("Indoor coil jet wash, outdoor condenser cleaning, and filter sanitization").basePrice(499).priceType("FIXED").unit("per AC").sortOrder(1).active(true).build(),
            Service.builder().category(catAc).name("AC Gas Refilling & Leak Fix").description("R32/R410 refrigerant gas charging with nitrogen leak check").basePrice(1899).priceType("FIXED").unit("per unit").sortOrder(2).active(true).build()
        ));

        // 4. Admin User
        UserAccount admin = userRepository.save(UserAccount.builder()
                .email("admin@karyasetu.co")
                .passwordHash(adminPass)
                .fullName("KaryaSetu Operations Admin")
                .role(UserRole.ADMIN)
                .phone("+91 98000 00001")
                .build());

        // 5. Customer User
        UserAccount customer = userRepository.save(UserAccount.builder()
                .email("customer@karyasetu.co")
                .passwordHash(defaultPass)
                .fullName("Sandeep Verma")
                .role(UserRole.CUSTOMER)
                .phone("+91 98260 00000")
                .avatarUrl("https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=300&q=80")
                .build());

        addressRepository.save(Address.builder()
                .user(customer)
                .label("Home")
                .line1("Flat 402, Royal Palms, Scheme 54")
                .line2("Near C21 Mall, Vijay Nagar")
                .city("Indore")
                .pincode("452010")
                .isDefault(true)
                .build());

        addressRepository.save(Address.builder()
                .user(customer)
                .label("Office")
                .line1("Suite 301, Brilliant Solitaire, Scheme 78")
                .line2("Part II, Vijay Nagar")
                .city("Indore")
                .pincode("452010")
                .isDefault(false)
                .build());

        // 6. Worker 1: Ramu Lal Sharma (Electrician - VERIFIED)
        UserAccount ramuUser = userRepository.save(UserAccount.builder()
                .email("ramu.electrician@karyasetu.co")
                .passwordHash(defaultPass)
                .fullName("Ramu Lal Sharma")
                .role(UserRole.LABOUR)
                .phone("+91 98260 12345")
                .build());

        profileRepository.save(LabourProfile.builder()
                .user(ramuUser)
                .name("Ramu Lal Sharma")
                .phone("+91 98260 12345")
                .categoryId("electrician")
                .experienceYears(6)
                .area("Vijay Nagar & Sukhlia")
                .city("Indore")
                .serviceRadiusKm(15)
                .about("Govt ITI certified licensed electrician. 6+ years of expertise in residential wiring, short-circuit diagnostics, MCB panels, and solar/inverter backup systems.")
                .avatarUrl("https://images.unsplash.com/photo-1540569014015-19a7be504e3a?auto=format&fit=crop&w=300&q=80")
                .skillsCsv("House Wiring,Inverter Installation,MCB Repair,Switchboard Fitting,Geyser Connection,Solar Inverter")
                .dailyRate(650)
                .halfDayRate(380)
                .visitCharge(120)
                .online(true)
                .acceptsUrgent(true)
                .verified(true)
                .verifiedScore(96)
                .rating(4.9)
                .jobsDone(48)
                .build());

        kycDocRepository.save(KycDoc.builder()
                .user(ramuUser)
                .docType(KycDocType.AADHAAR)
                .status(KycDocStatus.VERIFIED)
                .fileName("ramu_aadhaar_front.jpg")
                .cloudinaryUrl("https://res.cloudinary.com/karyasetu/image/upload/kyc/ramu_aadhaar.jpg")
                .remarks("UIDAI verified via DigiLocker")
                .build());

        kycDocRepository.save(KycDoc.builder()
                .user(ramuUser)
                .docType(KycDocType.SKILL_CERTIFICATE)
                .status(KycDocStatus.VERIFIED)
                .fileName("iti_electrical_trade_cert.pdf")
                .cloudinaryUrl("https://res.cloudinary.com/karyasetu/image/upload/kyc/iti_cert.jpg")
                .remarks("ITI NCVT Trade Certificate verified")
                .build());

        walletRepository.save(Wallet.builder()
                .labour(ramuUser)
                .balance(3200)
                .totalEarned(31200)
                .totalWithdrawn(28000)
                .upiId("ramulal@oksbi")
                .build());

        // Working Availability Slots
        for (String day : List.of("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY")) {
            availabilityRepository.save(LabourAvailability.builder()
                    .labour(ramuUser)
                    .dayOfWeek(day)
                    .startTime("09:00")
                    .endTime("19:00")
                    .slotMinutes(60)
                    .active(true)
                    .build());
        }

        // 7. Worker 2: Vikram Singh Chauhan (Plumber - VERIFIED)
        UserAccount vikramUser = userRepository.save(UserAccount.builder()
                .email("vikram.plumber@karyasetu.co")
                .passwordHash(defaultPass)
                .fullName("Vikram Singh Chauhan")
                .role(UserRole.LABOUR)
                .phone("+91 98930 98765")
                .build());

        profileRepository.save(LabourProfile.builder()
                .user(vikramUser)
                .name("Vikram Singh Chauhan")
                .phone("+91 98930 98765")
                .categoryId("plumber")
                .experienceYears(8)
                .area("Palasia & Bhanwarkuan")
                .city("Indore")
                .serviceRadiusKm(18)
                .about("Specialist in underground CPVC pipe leakage detection, sanitary fixtures, diverters, and automated water booster pump setups.")
                .avatarUrl("https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=300&q=80")
                .skillsCsv("CPVC Piping,Bathroom Fittings,Water Tank Cleaning,Leakage Sealing,Booster Pump Repair")
                .dailyRate(700)
                .halfDayRate(400)
                .visitCharge(150)
                .online(true)
                .acceptsUrgent(true)
                .verified(true)
                .verifiedScore(94)
                .rating(4.8)
                .jobsDone(62)
                .build());

        kycDocRepository.save(KycDoc.builder()
                .user(vikramUser)
                .docType(KycDocType.AADHAAR)
                .status(KycDocStatus.VERIFIED)
                .fileName("vikram_aadhaar.pdf")
                .cloudinaryUrl("https://res.cloudinary.com/karyasetu/image/upload/kyc/vikram_aadhaar.jpg")
                .remarks("Verified by Admin")
                .build());

        walletRepository.save(Wallet.builder()
                .labour(vikramUser)
                .balance(1400)
                .totalEarned(43400)
                .totalWithdrawn(42000)
                .upiId("vikramsingh@okhdfcbank")
                .build());

        // 8. Worker 3: Dinesh Mistri (Carpenter - VERIFIED)
        UserAccount dineshUser = userRepository.save(UserAccount.builder()
                .email("dinesh.carpenter@karyasetu.co")
                .passwordHash(defaultPass)
                .fullName("Dinesh Mistri")
                .role(UserRole.LABOUR)
                .phone("+91 97130 54321")
                .build());

        profileRepository.save(LabourProfile.builder()
                .user(dineshUser)
                .name("Dinesh Mistri")
                .phone("+91 97130 54321")
                .categoryId("carpenter")
                .experienceYears(5)
                .area("Rau & Rajendra Nagar")
                .city("Indore")
                .serviceRadiusKm(12)
                .about("Expert in custom wooden wardrobe repair, hydraulic soft-close hinges, TV unit installation, and modern lock fittings.")
                .avatarUrl("https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=300&q=80")
                .skillsCsv("Modular Kitchen,Door Hinges,Wardrobe Repair,Wood Polish,Godrej Lock Fitting")
                .dailyRate(650)
                .halfDayRate(350)
                .visitCharge(100)
                .online(true)
                .acceptsUrgent(false)
                .verified(true)
                .verifiedScore(90)
                .rating(4.7)
                .jobsDone(29)
                .build());

        walletRepository.save(Wallet.builder()
                .labour(dineshUser)
                .balance(650)
                .totalEarned(18850)
                .totalWithdrawn(18200)
                .upiId("dineshmistri@icici")
                .build());

        // 9. Worker 4: Rajesh Yadav (Painter - PENDING KYC QUEUE FOR DEMO)
        UserAccount rajeshUser = userRepository.save(UserAccount.builder()
                .email("rajesh.painter@karyasetu.co")
                .passwordHash(defaultPass)
                .fullName("Rajesh Yadav")
                .role(UserRole.LABOUR)
                .phone("+91 98270 11223")
                .build());

        profileRepository.save(LabourProfile.builder()
                .user(rajeshUser)
                .name("Rajesh Yadav")
                .phone("+91 98270 11223")
                .categoryId("painter")
                .experienceYears(4)
                .area("Bengali Square")
                .city("Indore")
                .serviceRadiusKm(10)
                .about("Interior wall distemper, acrylic premium emulsions, royal luxury texture paint, and waterproofing putty treatment.")
                .avatarUrl("https://images.unsplash.com/photo-1522075469751-3a6694fb2f61?auto=format&fit=crop&w=300&q=80")
                .skillsCsv("Asian Paints Emulsion,Texture Design,Waterproofing Putty,Wood Polish")
                .dailyRate(550)
                .halfDayRate(300)
                .visitCharge(100)
                .online(true)
                .acceptsUrgent(true)
                .verified(false) // Pending Review
                .verifiedScore(65)
                .rating(4.6)
                .jobsDone(14)
                .build());

        kycDocRepository.save(KycDoc.builder()
                .user(rajeshUser)
                .docType(KycDocType.AADHAAR)
                .status(KycDocStatus.UPLOADED)
                .fileName("rajesh_aadhaar_card.pdf")
                .cloudinaryUrl("https://res.cloudinary.com/karyasetu/image/upload/kyc/sample_aadhaar.png")
                .remarks("Awaiting document verification by Operations Admin")
                .build());

        kycDocRepository.save(KycDoc.builder()
                .user(rajeshUser)
                .docType(KycDocType.PAN)
                .status(KycDocStatus.UPLOADED)
                .fileName("rajesh_pan_card.jpg")
                .cloudinaryUrl("https://res.cloudinary.com/karyasetu/image/upload/kyc/sample_pan.png")
                .remarks("High quality scan submitted")
                .build());

        walletRepository.save(Wallet.builder()
                .labour(rajeshUser)
                .balance(0)
                .totalEarned(7700)
                .totalWithdrawn(7700)
                .upiId("rajeshyadav@paytm")
                .build());

        // 10. Sample Bookings & Orders
        // Booking 1: ACCEPTED with Arrival OTP 4829
        bookingRepository.save(Booking.builder()
                .bookingNumber("KS-104829")
                .customer(customer)
                .labour(ramuUser)
                .categoryId("electrician")
                .serviceType("VISIT")
                .scheduledDate(LocalDate.now().plusDays(1))
                .timeSlot("Morning (9 AM - 12 PM)")
                .serviceAddress("Flat 402, Royal Palms, Scheme 54, Vijay Nagar")
                .city("Indore")
                .pincode("452010")
                .customerPhone("+91 98260 00000")
                .customerName("Sandeep Verma")
                .problemDescription("Main MCB switchboard trips immediately whenever the heavy air conditioner is powered on. Needs short-circuit diagnostic check.")
                .status(BookingStatus.ACCEPTED)
                .visitCharge(120)
                .labourRate(120)
                .platformFee(20)
                .totalAmount(140)
                .otpCode("4829")
                .paid(false)
                .build());

        // Booking 2: COMPLETED with Payment & Review
        Booking booking2 = bookingRepository.save(Booking.builder()
                .bookingNumber("KS-103951")
                .customer(customer)
                .labour(vikramUser)
                .categoryId("plumber")
                .serviceType("HALF_DAY")
                .scheduledDate(LocalDate.now().minusDays(2))
                .timeSlot("Afternoon (2 PM - 5 PM)")
                .serviceAddress("Bungalow 12, Saket Nagar")
                .city("Indore")
                .pincode("452018")
                .customerPhone("+91 98260 00000")
                .customerName("Sandeep Verma")
                .problemDescription("Kitchen sink drainpipe leak fixing and bathroom hot/cold mixer tap replacement.")
                .status(BookingStatus.COMPLETED)
                .visitCharge(150)
                .labourRate(400)
                .platformFee(20)
                .totalAmount(420)
                .otpCode("9102")
                .otpVerifiedAt(LocalDateTime.now().minusDays(2))
                .paid(true)
                .build());

        paymentRepository.save(Payment.builder()
                .transactionId("TXN-PAY88902")
                .booking(booking2)
                .customer(customer)
                .amount(420)
                .platformCommission(20)
                .labourPayout(400)
                .paymentMethod(PaymentMethod.UPI)
                .status(PaymentStatus.COMPLETED)
                .gatewayReference("UPI-RAZORPAY-88319201")
                .paymentTime(LocalDateTime.now().minusDays(2))
                .build());

        reviewRepository.save(Review.builder()
                .booking(booking2)
                .customer(customer)
                .labour(vikramUser)
                .rating(5)
                .comment("Vikram arrived right on time, explained the issue clearly, and completed the bathroom mixer fitting with spotless cleanliness. Highly recommended professional!")
                .tagsCsv("Punctual,Clean Work,Fair Price,Expert Technician")
                .build());

        // 11. Initial Notifications
        notificationRepository.save(Notification.builder()
                .user(customer)
                .title("Booking Confirmed (#KS-104829)")
                .message("Ramu Lal Sharma (Electrician) has accepted your service booking for tomorrow morning (9 AM - 12 PM). Share your 4-digit OTP upon worker arrival.")
                .type("BOOKING")
                .linkUrl("/bookings")
                .read(false)
                .build());

        notificationRepository.save(Notification.builder()
                .user(ramuUser)
                .title("New Booking Assigned (#KS-104829)")
                .message("You have been assigned a switchboard repair job at Scheme 54, Vijay Nagar. Please verify Customer OTP upon arrival.")
                .type("BOOKING")
                .linkUrl("/labour")
                .read(false)
                .build());

        notificationRepository.save(Notification.builder()
                .user(admin)
                .title("2 New KYC Documents Pending Review")
                .message("Rajesh Yadav (Painter) has submitted Aadhaar & PAN for identity verification. Review documents in the Admin KYC queue.")
                .type("KYC")
                .linkUrl("/admin")
                .read(false)
                .build());

        log.info("KaryaSetu seed complete! Demo Accounts: Customer (customer@karyasetu.co), Worker (ramu.electrician@karyasetu.co), Admin (admin@karyasetu.co)");
    }
}
