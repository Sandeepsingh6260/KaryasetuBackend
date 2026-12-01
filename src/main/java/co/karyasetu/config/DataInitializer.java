package co.karyasetu.config;

import co.karyasetu.model.*;
import co.karyasetu.model.enums.*;
import co.karyasetu.repository.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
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
    private final PartnerBrandRepository partnerBrandRepository;
    private final CashbackOfferRepository cashbackOfferRepository;
    private final ClickTrackingRepository clickTrackingRepository;
    private final CashbackTransactionRepository cashbackTransactionRepository;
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
                .description("AC deep jet cleaning, Gas refilling, Washing machine, Fridge, RO & Microwave repair")
                .minDailyRate(600).maxDailyRate(1200).suggestedVisitCharge(200).displayOrder(6).active(true).build());

        Category catClean = categoryRepository.save(Category.builder()
                .slug("home_cleaning")
                .nameEn("Home & Deep Cleaning")
                .nameHi("घर व डीप क्लीनिंग")
                .icon("Sparkles")
                .description("Full home deep clean, bathroom, kitchen, sofa, carpet & water tank sanitization")
                .minDailyRate(500).maxDailyRate(1100).suggestedVisitCharge(149).displayOrder(7).active(true).build());

        Category catMaid = categoryRepository.save(Category.builder()
                .slug("maid_domestic")
                .nameEn("Instant Maid & Cook")
                .nameHi("घरेलू सहायक व कुक")
                .icon("Utensils")
                .description("Pronto/Snabbit-style 10-min house help, daily sweeping/mopping, cooking, utensils & elder care")
                .minDailyRate(450).maxDailyRate(900).suggestedVisitCharge(99).displayOrder(8).active(true).build());

        Category catPest = categoryRepository.save(Category.builder()
                .slug("pest_control")
                .nameEn("Pest Control")
                .nameHi("पेस्ट कंट्रोल")
                .icon("Bug")
                .description("Cockroach gel, termite drilling, bedbugs, mosquito & rodent control treatments")
                .minDailyRate(600).maxDailyRate(1500).suggestedVisitCharge(199).displayOrder(9).active(true).build());

        Category catSalon = categoryRepository.save(Category.builder()
                .slug("salon_grooming")
                .nameEn("Salon & Grooming")
                .nameHi("सैलून व ग्रूमिंग")
                .icon("Scissors")
                .description("Urban-style salon at home: haircut, facial, waxing, manicure, pedicure & spa massage")
                .minDailyRate(500).maxDailyRate(1500).suggestedVisitCharge(99).displayOrder(10).active(true).build());

        Category catLabour = categoryRepository.save(Category.builder()
                .slug("construction_labour")
                .nameEn("Construction & Daily Labour")
                .nameHi("निर्माण व दैनिक मजदूर")
                .icon("HardHat")
                .description("On-demand mazdoor/helper, bar bender (sariya), shuttering carpenter, tile mistri & demolition")
                .minDailyRate(500).maxDailyRate(1100).suggestedVisitCharge(100).displayOrder(11).active(true).build());

        Category catPackers = categoryRepository.save(Category.builder()
                .slug("packers_movers")
                .nameEn("Packers, Movers & Loaders")
                .nameHi("पैकर्स, मूवर्स व लोडर")
                .icon("Truck")
                .description("House/office shifting, furniture packing, loading/unloading labour & tempo helper")
                .minDailyRate(600).maxDailyRate(1400).suggestedVisitCharge(199).displayOrder(12).active(true).build());

        Category catWelder = categoryRepository.save(Category.builder()
                .slug("welder_fabricator")
                .nameEn("Welder & Fabrication")
                .nameHi("वेल्डर व फैब्रिकेशन")
                .icon("Flame")
                .description("MS/SS gate, window grill, tin shed roofing, railing & rolling shutter repair")
                .minDailyRate(700).maxDailyRate(1300).suggestedVisitCharge(150).displayOrder(13).active(true).build());

        Category catCctv = categoryRepository.save(Category.builder()
                .slug("cctv_smart_home")
                .nameEn("CCTV & Smart Home")
                .nameHi("सीसीटीवी व स्मार्ट होम")
                .icon("Camera")
                .description("CCTV camera installation, DVR/NVR setup, Wi-Fi mesh, smart lock & video doorbell")
                .minDailyRate(650).maxDailyRate(1300).suggestedVisitCharge(199).displayOrder(14).active(true).build());

        Category catGarden = categoryRepository.save(Category.builder()
                .slug("gardening_landscaping")
                .nameEn("Gardener & Landscaping")
                .nameHi("माली व बागवानी")
                .icon("Trees")
                .description("Home garden maintenance, lawn mowing, balcony pots, soil repotting & tree pruning")
                .minDailyRate(450).maxDailyRate(900).suggestedVisitCharge(120).displayOrder(15).active(true).build());

        Category catDriver = categoryRepository.save(Category.builder()
                .slug("driver_valet")
                .nameEn("Driver & Valet")
                .nameHi("ड्राइवर व वैलेट")
                .icon("Car")
                .description("Hourly city driver, outstation chauffeur, commercial driver & event valet")
                .minDailyRate(600).maxDailyRate(1200).suggestedVisitCharge(99).displayOrder(16).active(true).build());

        Category catSecurity = categoryRepository.save(Category.builder()
                .slug("security_bouncer")
                .nameEn("Security & Bouncer")
                .nameHi("सिक्योरिटी गार्ड व बाउंसर")
                .icon("Shield")
                .description("Verified residential/office security guards, night watchmen & event bouncers")
                .minDailyRate(600).maxDailyRate(1500).suggestedVisitCharge(150).displayOrder(17).active(true).build());

        Category catAuto = categoryRepository.save(Category.builder()
                .slug("auto_car_care")
                .nameEn("Car & Bike Care")
                .nameHi("कार व बाइक केयर")
                .icon("Wrench")
                .description("Doorstep foam car wash, interior vacuuming, ceramic polish & battery jump-start")
                .minDailyRate(400).maxDailyRate(1000).suggestedVisitCharge(149).displayOrder(18).active(true).build());

        Category catLaundry = categoryRepository.save(Category.builder()
                .slug("tailor_laundry")
                .nameEn("Laundry & Tailor")
                .nameHi("लॉन्ड्री व दर्जी")
                .icon("Shirt")
                .description("Doorstep wash & steam iron, dry cleaning, curtain steam & tailoring alterations")
                .minDailyRate(400).maxDailyRate(900).suggestedVisitCharge(99).displayOrder(19).active(true).build());

        Category catFactory = categoryRepository.save(Category.builder()
                .slug("industrial_factory")
                .nameEn("Factory & Warehouse Staff")
                .nameHi("फैक्ट्री व गोदाम स्टाफ")
                .icon("Factory")
                .description("Bulk supply: warehouse pickers/packers, forklift operators, machine helpers & housekeeping")
                .minDailyRate(550).maxDailyRate(1200).suggestedVisitCharge(150).displayOrder(20).active(true).build());

        // 3. Sub-Services Catalog (Urban Company, Pronto, Snabbit & Blue-Collar Labour Supply)
        serviceRepository.saveAll(List.of(
            Service.builder().category(catElec).name("Switchboard & Socket Repair").description("Replacement of switches, sockets, or repairing burnt wiring").basePrice(149).priceType("FIXED").unit("per point").sortOrder(1).active(true).build(),
            Service.builder().category(catElec).name("Inverter & Battery Installation").description("Dual battery inverter wiring, setup, and safety testing").basePrice(499).priceType("FIXED").unit("per installation").sortOrder(2).active(true).build(),
            Service.builder().category(catElec).name("Fan, Chandelier & LED Fitting").description("Ceiling fan, exhaust fan, and decorative light installation").basePrice(199).priceType("FIXED").unit("per unit").sortOrder(3).active(true).build(),
            Service.builder().category(catElec).name("MCB Box & Full House Wiring").description("Main distribution board, earthing & short-circuit troubleshooting").basePrice(650).priceType("DAILY").unit("8 hours").sortOrder(4).active(true).build(),

            Service.builder().category(catPlumb).name("Tap & Mixer Repair/Replace").description("Fixing dripping taps, angle valves, or mixer replacement").basePrice(199).priceType("FIXED").unit("per tap").sortOrder(1).active(true).build(),
            Service.builder().category(catPlumb).name("Water Tank Deep Cleaning").description("4-stage mechanical and antibacterial overhead tank cleaning").basePrice(799).priceType("FIXED").unit("up to 1000L").sortOrder(2).active(true).build(),
            Service.builder().category(catPlumb).name("Drainage & Toilet Blockage Clear").description("Kitchen sink, bathroom drain & commode jet unclogging").basePrice(349).priceType("FIXED").unit("per point").sortOrder(3).active(true).build(),
            Service.builder().category(catPlumb).name("Full Day Plumber on Demand").description("8 hours of comprehensive piping, drainage & sanitary setup").basePrice(700).priceType("DAILY").unit("8 hours").sortOrder(4).active(true).build(),

            Service.builder().category(catCarp).name("Door Lock & Handle Fitting").description("Godrej/Yale mortise lock installation and alignment").basePrice(299).priceType("FIXED").unit("per lock").sortOrder(1).active(true).build(),
            Service.builder().category(catCarp).name("Modular Hinge & Drawer Repair").description("Hydraulic soft-close hinge replacement and drawer track fixing").basePrice(249).priceType("FIXED").unit("per unit").sortOrder(2).active(true).build(),
            Service.builder().category(catCarp).name("Furniture Assembly & Wood Polish").description("IKEA/flat-pack bed, wardrobe assembly & melamine polishing").basePrice(599).priceType("FIXED").unit("per item").sortOrder(3).active(true).build(),

            Service.builder().category(catPaint).name("1 Room Wall Painting & Putty").description("Asian Paints / Berger emulsion 2-coat painting with wall putty touchup").basePrice(2499).priceType("FIXED").unit("per room").sortOrder(1).active(true).build(),
            Service.builder().category(catPaint).name("Bathroom & Roof Waterproofing").description("Dr. Fixit / Damp-proof chemical coating for leakage prevention").basePrice(1499).priceType("FIXED").unit("per area").sortOrder(2).active(true).build(),
            Service.builder().category(catPaint).name("Full Day Painter on Demand").description("Skilled interior/exterior painter for 8-hour shift").basePrice(650).priceType("DAILY").unit("8 hours").sortOrder(3).active(true).build(),

            Service.builder().category(catMason).name("Floor Tile & Granite Fixing").description("Broken tile replacement, grouting & marble skirting repair").basePrice(499).priceType("FIXED").unit("up to 5 tiles").sortOrder(1).active(true).build(),
            Service.builder().category(catMason).name("Wall Plaster & Brick Masonry").description("Cement plaster patching, wall alteration & civil repair").basePrice(800).priceType("DAILY").unit("8 hours").sortOrder(2).active(true).build(),

            Service.builder().category(catAc).name("AC Deep Jet Cleaning").description("Indoor coil jet wash, outdoor condenser cleaning, and filter sanitization").basePrice(499).priceType("FIXED").unit("per AC").sortOrder(1).active(true).build(),
            Service.builder().category(catAc).name("AC Gas Refilling & Leak Fix").description("R32/R410 refrigerant gas charging with nitrogen leak check").basePrice(1899).priceType("FIXED").unit("per unit").sortOrder(2).active(true).build(),
            Service.builder().category(catAc).name("Washing Machine & Fridge Repair").description("Front/top load drum, PCB, compressor & cooling fault diagnosis").basePrice(349).priceType("FIXED").unit("visit + check").sortOrder(3).active(true).build(),
            Service.builder().category(catAc).name("RO Water Purifier Service & Filter").description("Membrane, sediment & carbon filter replacement with TDS check").basePrice(599).priceType("FIXED").unit("per service").sortOrder(4).active(true).build(),
            Service.builder().category(catAc).name("Geyser & Microwave Repair").description("Heating coil, thermostat & magnetron repair at doorstep").basePrice(299).priceType("FIXED").unit("per unit").sortOrder(5).active(true).build(),

            Service.builder().category(catClean).name("Full Home Deep Cleaning (2BHK)").description("Complete floor scrubbing, window glass, cobweb & fan deep cleaning").basePrice(2999).priceType("FIXED").unit("2BHK").sortOrder(1).active(true).build(),
            Service.builder().category(catClean).name("Bathroom & Kitchen Sanitization").description("Hard water stain removal, chimney degreasing & tile descaling").basePrice(599).priceType("FIXED").unit("per bathroom").sortOrder(2).active(true).build(),
            Service.builder().category(catClean).name("Sofa & Carpet Shampooing").description("Fabric vacuuming, stain extraction & foam shampooing").basePrice(699).priceType("FIXED").unit("5-seater").sortOrder(3).active(true).build(),

            Service.builder().category(catMaid).name("10-Min Instant House Help (Pronto Style)").description("Quick sweeping, mopping, utensil washing & dusting on hourly basis").basePrice(149).priceType("HOURLY").unit("per hour").sortOrder(1).active(true).build(),
            Service.builder().category(catMaid).name("Home Cook (Breakfast / Lunch / Dinner)").description("Hygienic home-style North/South Indian cooking at your kitchen").basePrice(299).priceType("FIXED").unit("per meal").sortOrder(2).active(true).build(),
            Service.builder().category(catMaid).name("Full Day Maid / Babysitter / Elder Care").description("Verified full-day domestic helper for home, kids, or senior care").basePrice(650).priceType("DAILY").unit("8 hours").sortOrder(3).active(true).build(),

            Service.builder().category(catPest).name("Cockroach & Ant Gel Treatment").description("Odorless herbal gel & spray treatment for kitchen and home").basePrice(899).priceType("FIXED").unit("up to 2BHK").sortOrder(1).active(true).build(),
            Service.builder().category(catPest).name("Termite Drilling & Wood Protection").description("Drill-fill-seal anti-termite barrier with 1-year warranty").basePrice(2499).priceType("FIXED").unit("per home").sortOrder(2).active(true).build(),
            Service.builder().category(catPest).name("Bedbugs & Mosquito Fogging").description("Double-session deep spray for mattresses, beds & balconies").basePrice(1199).priceType("FIXED").unit("per session").sortOrder(3).active(true).build(),

            Service.builder().category(catSalon).name("Men's Haircut, Beard & Head Massage").description("Urban-style hygienic grooming kit at your doorstep").basePrice(299).priceType("FIXED").unit("per session").sortOrder(1).active(true).build(),
            Service.builder().category(catSalon).name("Women's Salon: Waxing, Facial & Threading").description("Rica/honey waxing, O3+ cleanup & manicure/pedicure at home").basePrice(999).priceType("FIXED").unit("package").sortOrder(2).active(true).build(),
            Service.builder().category(catSalon).name("Deep Tissue / Ayurvedic Spa Massage").description("60-min stress relief massage with aromatic oils").basePrice(1199).priceType("FIXED").unit("60 mins").sortOrder(3).active(true).build(),

            Service.builder().category(catLabour).name("Construction Helper / Mazdoor (Daily)").description("Verified unskilled labour for material shifting, mixing & site support").basePrice(550).priceType("DAILY").unit("8 hours").sortOrder(1).active(true).build(),
            Service.builder().category(catLabour).name("Bar Bender (Sariya Mistri) & Shuttering").description("Skilled RCC steel tying and formwork/shuttering carpenter").basePrice(850).priceType("DAILY").unit("8 hours").sortOrder(2).active(true).build(),
            Service.builder().category(catLabour).name("Site Demolition & Debris Clearing").description("Wall breaking, rubble bagging and site cleanup crew").basePrice(650).priceType("DAILY").unit("per worker").sortOrder(3).active(true).build(),

            Service.builder().category(catPackers).name("2-Helper Loading & Unloading Crew").description("Trained loaders for heavy furniture, appliances & carton shifting").basePrice(999).priceType("HALF_DAY").unit("4 hours").sortOrder(1).active(true).build(),
            Service.builder().category(catPackers).name("1BHK / 2BHK Local Home Shifting").description("Bubble-wrap packing, dismantling, tempo transport & re-assembly").basePrice(3499).priceType("FIXED").unit("local city").sortOrder(2).active(true).build(),

            Service.builder().category(catWelder).name("Main Gate, Grill & Rolling Shutter Repair").description("Arc welding, hinge repair, lock welding & shutter spring fix").basePrice(499).priceType("FIXED").unit("visit + weld").sortOrder(1).active(true).build(),
            Service.builder().category(catWelder).name("Terrace Tin Shed & Railing Fabrication").description("Custom MS/SS fabrication for balcony railing and parking sheds").basePrice(950).priceType("DAILY").unit("8 hours").sortOrder(2).active(true).build(),

            Service.builder().category(catCctv).name("2-Camera CCTV Installation & DVR Setup").description("HD/IP camera mounting, cabling & mobile app remote view setup").basePrice(1299).priceType("FIXED").unit("installation").sortOrder(1).active(true).build(),
            Service.builder().category(catCctv).name("Smart Lock & Video Doorbell Setup").description("Biometric door lock fitting and Wi-Fi doorbell configuration").basePrice(799).priceType("FIXED").unit("per device").sortOrder(2).active(true).build(),

            Service.builder().category(catGarden).name("Gardener (Mali) & Lawn Maintenance").description("Grass cutting, hedge trimming, fertilizer & seasonal planting").basePrice(499).priceType("HALF_DAY").unit("4 hours").sortOrder(1).active(true).build(),
            Service.builder().category(catGarden).name("Balcony Garden & Pot Setup").description("Soil mix, drainage prep & vertical planter installation").basePrice(799).priceType("FIXED").unit("up to 10 pots").sortOrder(2).active(true).build(),

            Service.builder().category(catDriver).name("On-Demand City Driver (4 Hours)").description("Verified uniformed driver for automatic & manual cars").basePrice(449).priceType("HALF_DAY").unit("4 hours").sortOrder(1).active(true).build(),
            Service.builder().category(catDriver).name("Outstation / Full Day Chauffeur").description("12-hour highway & outstation driving duty").basePrice(999).priceType("DAILY").unit("12 hours").sortOrder(2).active(true).build(),

            Service.builder().category(catSecurity).name("Verified Security Guard (12-Hr Shift)").description("Uniformed guard for society gates, offices, shops & warehouses").basePrice(750).priceType("DAILY").unit("12 hours").sortOrder(1).active(true).build(),
            Service.builder().category(catSecurity).name("Event Bouncer & Crowd Control").description("Trained bouncers for weddings, concerts & corporate events").basePrice(1400).priceType("DAILY").unit("per event").sortOrder(2).active(true).build(),

            Service.builder().category(catAuto).name("Doorstep Car Foam Wash & Vacuum").description("Exterior snow-foam wash, dashboard polish & interior vacuuming").basePrice(399).priceType("FIXED").unit("per car").sortOrder(1).active(true).build(),
            Service.builder().category(catAuto).name("Emergency Battery Jump-Start & Mechanic").description("Instant roadside/home car & bike jump-start and minor repair").basePrice(299).priceType("FIXED").unit("per visit").sortOrder(2).active(true).build(),

            Service.builder().category(catLaundry).name("Wash, Dry & Steam Iron (Per Kg)").description("Doorstep pickup & delivery within 24 hours").basePrice(99).priceType("FIXED").unit("per kg").sortOrder(1).active(true).build(),
            Service.builder().category(catLaundry).name("Home Visit Tailor & Alterations").description("Blouse, suit, trouser & curtain measurement/alteration at home").basePrice(249).priceType("FIXED").unit("visit + 2 items").sortOrder(2).active(true).build(),

            Service.builder().category(catFactory).name("Warehouse Picker, Packer & Loader").description("Shift-based industrial manpower for e-commerce & dark stores").basePrice(600).priceType("DAILY").unit("8 hours").sortOrder(1).active(true).build(),
            Service.builder().category(catFactory).name("Factory Machine Helper & Housekeeping").description("Verified industrial floor helpers, cleaners & packaging staff").basePrice(580).priceType("DAILY").unit("8 hours").sortOrder(2).active(true).build()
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

        // 12. Partner Brands, Cashback Offers & Sample Cashback Transactions
        PartnerBrand amazon = partnerBrandRepository.save(PartnerBrand.builder()
                .name("Amazon India")
                .slug("amazon")
                .logoUrl("https://logo.clearbit.com/amazon.in")
                .categorySlug("electronics")
                .description("Shop electronics, home appliances, tools, and daily essentials with instant KaryaSetu cashback.")
                .affiliateBaseUrl("https://www.amazon.in")
                .cashbackType(CashbackType.PERCENTAGE)
                .cashbackValue(new BigDecimal("4.50"))
                .userSharePercent(60)
                .trackingSpeed("Tracks in 12 hrs")
                .confirmationDays(30)
                .active(true)
                .featured(true)
                .build());

        PartnerBrand flipkart = partnerBrandRepository.save(PartnerBrand.builder()
                .name("Flipkart")
                .slug("flipkart")
                .logoUrl("https://logo.clearbit.com/flipkart.com")
                .categorySlug("electronics")
                .description("Mobiles, appliances, fashion & home improvement deals with verified cashback rewards.")
                .affiliateBaseUrl("https://www.flipkart.com")
                .cashbackType(CashbackType.PERCENTAGE)
                .cashbackValue(new BigDecimal("5.00"))
                .userSharePercent(60)
                .trackingSpeed("Tracks in 24 hrs")
                .confirmationDays(35)
                .active(true)
                .featured(true)
                .build());

        PartnerBrand myntra = partnerBrandRepository.save(PartnerBrand.builder()
                .name("Myntra")
                .slug("myntra")
                .logoUrl("https://logo.clearbit.com/myntra.com")
                .categorySlug("fashion")
                .description("Top fashion, footwear & lifestyle brands with extra cashback on every order.")
                .affiliateBaseUrl("https://www.myntra.com")
                .cashbackType(CashbackType.PERCENTAGE)
                .cashbackValue(new BigDecimal("7.50"))
                .userSharePercent(65)
                .trackingSpeed("Tracks in 6 hrs")
                .confirmationDays(30)
                .active(true)
                .featured(true)
                .build());

        PartnerBrand nykaa = partnerBrandRepository.save(PartnerBrand.builder()
                .name("Nykaa")
                .slug("nykaa")
                .logoUrl("https://logo.clearbit.com/nykaa.com")
                .categorySlug("beauty")
                .description("Skincare, personal care & grooming products with flat and percentage rewards.")
                .affiliateBaseUrl("https://www.nykaa.com")
                .cashbackType(CashbackType.PERCENTAGE)
                .cashbackValue(new BigDecimal("6.00"))
                .userSharePercent(60)
                .trackingSpeed("Tracks in 24 hrs")
                .confirmationDays(25)
                .active(true)
                .featured(false)
                .build());

        PartnerBrand swiggy = partnerBrandRepository.save(PartnerBrand.builder()
                .name("Swiggy")
                .slug("swiggy")
                .logoUrl("https://logo.clearbit.com/swiggy.com")
                .categorySlug("food")
                .description("Food delivery & Instamart groceries with flat cashback on eligible orders.")
                .affiliateBaseUrl("https://www.swiggy.com")
                .cashbackType(CashbackType.FLAT)
                .cashbackValue(new BigDecimal("45.00"))
                .userSharePercent(70)
                .trackingSpeed("Tracks in 2 hrs")
                .confirmationDays(15)
                .active(true)
                .featured(true)
                .build());

        PartnerBrand makemytrip = partnerBrandRepository.save(PartnerBrand.builder()
                .name("MakeMyTrip")
                .slug("makemytrip")
                .logoUrl("https://logo.clearbit.com/makemytrip.com")
                .categorySlug("travel")
                .description("Flights, hotels, and bus bookings with flat rewards per confirmed trip.")
                .affiliateBaseUrl("https://www.makemytrip.com")
                .cashbackType(CashbackType.FLAT)
                .cashbackValue(new BigDecimal("250.00"))
                .userSharePercent(60)
                .trackingSpeed("Tracks in 24 hrs")
                .confirmationDays(45)
                .active(true)
                .featured(false)
                .build());

        PartnerBrand ajio = partnerBrandRepository.save(PartnerBrand.builder()
                .name("AJIO")
                .slug("ajio")
                .logoUrl("https://logo.clearbit.com/ajio.com")
                .categorySlug("fashion")
                .description("Curated fashion & accessories with high cashback rates.")
                .affiliateBaseUrl("https://www.ajio.com")
                .cashbackType(CashbackType.PERCENTAGE)
                .cashbackValue(new BigDecimal("8.00"))
                .userSharePercent(60)
                .trackingSpeed("Tracks in 24 hrs")
                .confirmationDays(30)
                .active(true)
                .featured(false)
                .build());

        PartnerBrand zomato = partnerBrandRepository.save(PartnerBrand.builder()
                .name("Zomato")
                .slug("zomato")
                .logoUrl("https://logo.clearbit.com/zomato.com")
                .categorySlug("food")
                .description("Order from top restaurants and earn flat cashback on dining & delivery.")
                .affiliateBaseUrl("https://www.zomato.com")
                .cashbackType(CashbackType.FLAT)
                .cashbackValue(new BigDecimal("35.00"))
                .userSharePercent(65)
                .trackingSpeed("Tracks in 4 hrs")
                .confirmationDays(15)
                .active(true)
                .featured(false)
                .build());

        // Additional Super App Partner Companies (Services, Shopping, Grocery, Travel, Health, Home)
        partnerBrandRepository.saveAll(List.of(
            PartnerBrand.builder().name("Urban Company").slug("urban-company").logoUrl("https://logo.clearbit.com/urbancompany.com").categorySlug("services").description("Book salon, deep cleaning, AC repair & home services with KaryaSetu cashback.").affiliateBaseUrl("https://www.urbancompany.com").cashbackType(CashbackType.PERCENTAGE).cashbackValue(new BigDecimal("5.00")).userSharePercent(65).trackingSpeed("Tracks in 12 hrs").confirmationDays(20).active(true).featured(true).build(),
            PartnerBrand.builder().name("Pronto").slug("pronto").logoUrl("https://logo.clearbit.com/pronto.co").categorySlug("services").description("10-minute instant house help, maid & daily chores with verified cashback.").affiliateBaseUrl("https://www.withpronto.com").cashbackType(CashbackType.FLAT).cashbackValue(new BigDecimal("40.00")).userSharePercent(70).trackingSpeed("Tracks in 4 hrs").confirmationDays(15).active(true).featured(true).build(),
            PartnerBrand.builder().name("Porter").slug("porter").logoUrl("https://logo.clearbit.com/porter.in").categorySlug("services").description("Mini trucks, two-wheeler parcel delivery & packers/movers with rewards.").affiliateBaseUrl("https://porter.in").cashbackType(CashbackType.FLAT).cashbackValue(new BigDecimal("60.00")).userSharePercent(65).trackingSpeed("Tracks in 6 hrs").confirmationDays(15).active(true).featured(false).build(),
            PartnerBrand.builder().name("NoBroker").slug("nobroker").logoUrl("https://logo.clearbit.com/nobroker.in").categorySlug("services").description("Packers & movers, painting, cleaning & rent agreements with flat cashback.").affiliateBaseUrl("https://www.nobroker.in").cashbackType(CashbackType.FLAT).cashbackValue(new BigDecimal("200.00")).userSharePercent(60).trackingSpeed("Tracks in 24 hrs").confirmationDays(30).active(true).featured(false).build(),
            PartnerBrand.builder().name("Meesho").slug("meesho").logoUrl("https://logo.clearbit.com/meesho.com").categorySlug("fashion").description("Budget fashion, kitchenware & daily essentials with high cashback.").affiliateBaseUrl("https://www.meesho.com").cashbackType(CashbackType.PERCENTAGE).cashbackValue(new BigDecimal("6.50")).userSharePercent(60).trackingSpeed("Tracks in 24 hrs").confirmationDays(30).active(true).featured(false).build(),
            PartnerBrand.builder().name("Tata CLiQ").slug("tata-cliq").logoUrl("https://logo.clearbit.com/tatacliq.com").categorySlug("fashion").description("Authentic luxury & lifestyle brands from Tata with instant rewards.").affiliateBaseUrl("https://www.tatacliq.com").cashbackType(CashbackType.PERCENTAGE).cashbackValue(new BigDecimal("5.50")).userSharePercent(60).trackingSpeed("Tracks in 24 hrs").confirmationDays(30).active(true).featured(false).build(),
            PartnerBrand.builder().name("Croma").slug("croma").logoUrl("https://logo.clearbit.com/croma.com").categorySlug("electronics").description("Laptops, TVs, ACs & Tata electronics with verified cashback.").affiliateBaseUrl("https://www.croma.com").cashbackType(CashbackType.PERCENTAGE).cashbackValue(new BigDecimal("3.50")).userSharePercent(60).trackingSpeed("Tracks in 24 hrs").confirmationDays(30).active(true).featured(true).build(),
            PartnerBrand.builder().name("Reliance Digital").slug("reliance-digital").logoUrl("https://logo.clearbit.com/reliancedigital.in").categorySlug("electronics").description("Consumer electronics, mobile phones & home appliances.").affiliateBaseUrl("https://www.reliancedigital.in").cashbackType(CashbackType.PERCENTAGE).cashbackValue(new BigDecimal("3.00")).userSharePercent(60).trackingSpeed("Tracks in 24 hrs").confirmationDays(30).active(true).featured(false).build(),
            PartnerBrand.builder().name("boAt").slug("boat").logoUrl("https://logo.clearbit.com/boat-lifestyle.com").categorySlug("electronics").description("Audio gear, smartwatches & speakers with extra partner cashback.").affiliateBaseUrl("https://www.boat-lifestyle.com").cashbackType(CashbackType.PERCENTAGE).cashbackValue(new BigDecimal("8.00")).userSharePercent(65).trackingSpeed("Tracks in 12 hrs").confirmationDays(25).active(true).featured(false).build(),
            PartnerBrand.builder().name("Blinkit").slug("blinkit").logoUrl("https://logo.clearbit.com/blinkit.com").categorySlug("food").description("10-minute groceries, snacks & home essentials with flat cashback.").affiliateBaseUrl("https://blinkit.com").cashbackType(CashbackType.FLAT).cashbackValue(new BigDecimal("30.00")).userSharePercent(70).trackingSpeed("Tracks in 2 hrs").confirmationDays(10).active(true).featured(true).build(),
            PartnerBrand.builder().name("Zepto").slug("zepto").logoUrl("https://logo.clearbit.com/zeptonow.com").categorySlug("food").description("Instant 10-minute grocery & daily needs delivery with cashback.").affiliateBaseUrl("https://www.zeptonow.com").cashbackType(CashbackType.FLAT).cashbackValue(new BigDecimal("35.00")).userSharePercent(70).trackingSpeed("Tracks in 2 hrs").confirmationDays(10).active(true).featured(false).build(),
            PartnerBrand.builder().name("BigBasket").slug("bigbasket").logoUrl("https://logo.clearbit.com/bigbasket.com").categorySlug("food").description("Monthly ration, fresh fruits & Tata grocery basket rewards.").affiliateBaseUrl("https://www.bigbasket.com").cashbackType(CashbackType.PERCENTAGE).cashbackValue(new BigDecimal("4.00")).userSharePercent(60).trackingSpeed("Tracks in 12 hrs").confirmationDays(20).active(true).featured(false).build(),
            PartnerBrand.builder().name("Domino's").slug("dominos").logoUrl("https://logo.clearbit.com/dominos.co.in").categorySlug("food").description("Hot pizza delivery with flat KaryaSetu cashback on every order.").affiliateBaseUrl("https://www.dominos.co.in").cashbackType(CashbackType.FLAT).cashbackValue(new BigDecimal("50.00")).userSharePercent(65).trackingSpeed("Tracks in 4 hrs").confirmationDays(15).active(true).featured(false).build(),
            PartnerBrand.builder().name("Goibibo").slug("goibibo").logoUrl("https://logo.clearbit.com/goibibo.com").categorySlug("travel").description("Flights, hotels, trains & cabs with flat travel rewards.").affiliateBaseUrl("https://www.goibibo.com").cashbackType(CashbackType.FLAT).cashbackValue(new BigDecimal("220.00")).userSharePercent(60).trackingSpeed("Tracks in 24 hrs").confirmationDays(40).active(true).featured(false).build(),
            PartnerBrand.builder().name("Cleartrip").slug("cleartrip").logoUrl("https://logo.clearbit.com/cleartrip.com").categorySlug("travel").description("Domestic & international flight and hotel bookings.").affiliateBaseUrl("https://www.cleartrip.com").cashbackType(CashbackType.FLAT).cashbackValue(new BigDecimal("200.00")).userSharePercent(60).trackingSpeed("Tracks in 24 hrs").confirmationDays(40).active(true).featured(false).build(),
            PartnerBrand.builder().name("redBus").slug("redbus").logoUrl("https://logo.clearbit.com/redbus.in").categorySlug("travel").description("Bus tickets across India with instant cashback.").affiliateBaseUrl("https://www.redbus.in").cashbackType(CashbackType.FLAT).cashbackValue(new BigDecimal("45.00")).userSharePercent(65).trackingSpeed("Tracks in 6 hrs").confirmationDays(20).active(true).featured(false).build(),
            PartnerBrand.builder().name("Mamaearth").slug("mamaearth").logoUrl("https://logo.clearbit.com/mamaearth.in").categorySlug("beauty").description("Natural skincare, haircare & baby care with high cashback.").affiliateBaseUrl("https://mamaearth.in").cashbackType(CashbackType.PERCENTAGE).cashbackValue(new BigDecimal("10.00")).userSharePercent(65).trackingSpeed("Tracks in 12 hrs").confirmationDays(25).active(true).featured(false).build(),
            PartnerBrand.builder().name("Tata 1mg").slug("tata-1mg").logoUrl("https://logo.clearbit.com/1mg.com").categorySlug("health").description("Medicines, lab tests & health supplements with verified cashback.").affiliateBaseUrl("https://www.1mg.com").cashbackType(CashbackType.PERCENTAGE).cashbackValue(new BigDecimal("7.00")).userSharePercent(60).trackingSpeed("Tracks in 12 hrs").confirmationDays(25).active(true).featured(true).build(),
            PartnerBrand.builder().name("PharmEasy").slug("pharmeasy").logoUrl("https://logo.clearbit.com/pharmeasy.in").categorySlug("health").description("Online pharmacy, diagnostics & healthcare essentials.").affiliateBaseUrl("https://pharmeasy.in").cashbackType(CashbackType.PERCENTAGE).cashbackValue(new BigDecimal("6.50")).userSharePercent(60).trackingSpeed("Tracks in 12 hrs").confirmationDays(25).active(true).featured(false).build(),
            PartnerBrand.builder().name("Lenskart").slug("lenskart").logoUrl("https://logo.clearbit.com/lenskart.com").categorySlug("health").description("Eyeglasses, sunglasses & contact lenses with extra cashback.").affiliateBaseUrl("https://www.lenskart.com").cashbackType(CashbackType.PERCENTAGE).cashbackValue(new BigDecimal("8.00")).userSharePercent(60).trackingSpeed("Tracks in 24 hrs").confirmationDays(30).active(true).featured(false).build(),
            PartnerBrand.builder().name("Pepperfry").slug("pepperfry").logoUrl("https://logo.clearbit.com/pepperfry.com").categorySlug("home_living").description("Furniture, home decor, mattresses & modular fittings.").affiliateBaseUrl("https://www.pepperfry.com").cashbackType(CashbackType.PERCENTAGE).cashbackValue(new BigDecimal("5.50")).userSharePercent(60).trackingSpeed("Tracks in 24 hrs").confirmationDays(35).active(true).featured(false).build(),
            PartnerBrand.builder().name("FirstCry").slug("firstcry").logoUrl("https://logo.clearbit.com/firstcry.com").categorySlug("home_living").description("Baby & kids fashion, toys, diapers & nursery essentials.").affiliateBaseUrl("https://www.firstcry.com").cashbackType(CashbackType.PERCENTAGE).cashbackValue(new BigDecimal("6.00")).userSharePercent(60).trackingSpeed("Tracks in 24 hrs").confirmationDays(30).active(true).featured(false).build(),
            PartnerBrand.builder().name("BookMyShow").slug("bookmyshow").logoUrl("https://logo.clearbit.com/bookmyshow.com").categorySlug("others").description("Movie tickets, live concerts & events with flat cashback.").affiliateBaseUrl("https://in.bookmyshow.com").cashbackType(CashbackType.FLAT).cashbackValue(new BigDecimal("30.00")).userSharePercent(65).trackingSpeed("Tracks in 6 hrs").confirmationDays(15).active(true).featured(false).build(),
            PartnerBrand.builder().name("Udemy").slug("udemy").logoUrl("https://logo.clearbit.com/udemy.com").categorySlug("others").description("Skill courses, tech & career certifications with high cashback.").affiliateBaseUrl("https://www.udemy.com").cashbackType(CashbackType.PERCENTAGE).cashbackValue(new BigDecimal("12.00")).userSharePercent(60).trackingSpeed("Tracks in 12 hrs").confirmationDays(30).active(true).featured(false).build(),
            PartnerBrand.builder().name("Rapido").slug("rapido").logoUrl("https://logo.clearbit.com/rapido.bike").categorySlug("rides").description("Bike taxi, auto & cab rides with instant KaryaSetu cashback & ride vouchers.").affiliateBaseUrl("https://www.rapido.bike").cashbackType(CashbackType.FLAT).cashbackValue(new BigDecimal("25.00")).userSharePercent(70).trackingSpeed("Tracks in 2 hrs").confirmationDays(7).active(true).featured(true).build(),
            PartnerBrand.builder().name("Uber India").slug("uber").logoUrl("https://logo.clearbit.com/uber.com").categorySlug("rides").description("Uber Go, Premier, Auto & Moto rides with cashback on ride vouchers & trips.").affiliateBaseUrl("https://www.uber.com/in/en/").cashbackType(CashbackType.PERCENTAGE).cashbackValue(new BigDecimal("6.00")).userSharePercent(65).trackingSpeed("Tracks in 4 hrs").confirmationDays(10).active(true).featured(true).build(),
            PartnerBrand.builder().name("Ola Cabs").slug("ola").logoUrl("https://logo.clearbit.com/olacabs.com").categorySlug("rides").description("Ola Mini, Prime, Auto & Outstation cabs with flat cashback rewards.").affiliateBaseUrl("https://www.olacabs.com").cashbackType(CashbackType.FLAT).cashbackValue(new BigDecimal("30.00")).userSharePercent(65).trackingSpeed("Tracks in 4 hrs").confirmationDays(10).active(true).featured(false).build(),
            PartnerBrand.builder().name("Namma Yatri").slug("namma-yatri").logoUrl("https://logo.clearbit.com/nammayatri.in").categorySlug("rides").description("Zero-commission auto & cab rides with extra KaryaSetu loyalty cashback.").affiliateBaseUrl("https://nammayatri.in").cashbackType(CashbackType.FLAT).cashbackValue(new BigDecimal("20.00")).userSharePercent(75).trackingSpeed("Tracks in 2 hrs").confirmationDays(7).active(true).featured(false).build()
        ));

        PartnerBrand rapidoBrand = partnerBrandRepository.findBySlug("rapido").orElse(null);
        PartnerBrand uberBrand = partnerBrandRepository.findBySlug("uber").orElse(null);
        if (rapidoBrand != null) {
            cashbackOfferRepository.save(CashbackOffer.builder().brand(rapidoBrand).title("Flat ₹25 Cashback on First 3 Bike/Auto Rides").couponCode("KSRAPIDO25").offerUrl("https://www.rapido.bike").termsAndConditions("Valid on rides above ₹49").expiryDate(LocalDate.now().plusDays(30)).active(true).build());
        }
        if (uberBrand != null) {
            cashbackOfferRepository.save(CashbackOffer.builder().brand(uberBrand).title("6% Cashback on Uber Ride Vouchers & Airport Cabs").couponCode("KSUBER6").offerUrl("https://www.uber.com/in/en/").termsAndConditions("Applicable on Uber Auto, Go & Premier").expiryDate(LocalDate.now().plusDays(30)).active(true).build());
        }

        cashbackOfferRepository.saveAll(List.of(
            CashbackOffer.builder().brand(amazon).title("Up to 40% Off Power Tools & Home Hardware").couponCode("AMZTOOLS10").offerUrl("https://www.amazon.in/deals").termsAndConditions("Valid on select home improvement orders above ₹999").expiryDate(LocalDate.now().plusDays(30)).active(true).build(),
            CashbackOffer.builder().brand(flipkart).title("Extra ₹500 Off on Smart Appliances").couponCode("FKSMART500").offerUrl("https://www.flipkart.com/offers-store").termsAndConditions("Applicable on prepaid orders").expiryDate(LocalDate.now().plusDays(20)).active(true).build(),
            CashbackOffer.builder().brand(myntra).title("Flat 15% Extra on First Lifestyle Order").couponCode("MYNTRA15").offerUrl("https://www.myntra.com").termsAndConditions("Min cart ₹1499").expiryDate(LocalDate.now().plusDays(25)).active(true).build(),
            CashbackOffer.builder().brand(swiggy).title("Flat ₹45 Cashback on Instamart Orders").couponCode("INSTA45").offerUrl("https://www.swiggy.com/instamart").termsAndConditions("Valid once per user per week").expiryDate(LocalDate.now().plusDays(15)).active(true).build(),
            CashbackOffer.builder().brand(makemytrip).title("Flat ₹250 Cashback on Domestic Flights").couponCode("MMTFLY250").offerUrl("https://www.makemytrip.com/flights/").termsAndConditions("Valid on round-trip & one-way bookings").expiryDate(LocalDate.now().plusDays(45)).active(true).build()
        ));

        String click1 = UUID.randomUUID().toString();
        String click2 = UUID.randomUUID().toString();
        clickTrackingRepository.save(ClickTracking.builder().clickUuid(click1).user(customer).brand(amazon).clickedAt(LocalDateTime.now().minusDays(3)).build());
        clickTrackingRepository.save(ClickTracking.builder().clickUuid(click2).user(customer).brand(myntra).clickedAt(LocalDateTime.now().minusDays(10)).build());

        cashbackTransactionRepository.save(CashbackTransaction.builder()
                .clickUuid(click1)
                .user(customer)
                .brand(amazon)
                .merchantOrderId("AMZ-408-9921044")
                .orderAmount(new BigDecimal("3499.00"))
                .totalCommission(new BigDecimal("250.00"))
                .userCashbackAmount(new BigDecimal("150.00"))
                .status(CashbackStatus.PENDING)
                .expectedConfirmDate(LocalDate.now().plusDays(27))
                .remarks("Awaiting return window completion")
                .build());

        cashbackTransactionRepository.save(CashbackTransaction.builder()
                .clickUuid(click2)
                .user(customer)
                .brand(myntra)
                .merchantOrderId("MYN-882104")
                .orderAmount(new BigDecimal("2200.00"))
                .totalCommission(new BigDecimal("200.00"))
                .userCashbackAmount(new BigDecimal("130.00"))
                .status(CashbackStatus.CONFIRMED)
                .expectedConfirmDate(LocalDate.now().minusDays(1))
                .remarks("Verified and credited to wallet")
                .build());

        walletRepository.save(Wallet.builder()
                .labour(customer)
                .balance(130)
                .pendingBalance(150)
                .totalEarned(130)
                .totalWithdrawn(0)
                .upiId("sandeep.verma@okaxis")
                .build());

        log.info("KaryaSetu seed complete! Demo Accounts: Customer (customer@karyasetu.co), Worker (ramu.electrician@karyasetu.co), Admin (admin@karyasetu.co)");
    }
}
