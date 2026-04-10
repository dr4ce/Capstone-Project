package kz.sdu.cityhealth.booking.config;

import kz.sdu.cityhealth.booking.entity.*;
import kz.sdu.cityhealth.booking.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class DatabaseInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ClinicRepository clinicRepository;
    private final ProviderRepository providerRepository;
    private final ServiceRepository serviceRepository;
    private final ScheduleRepository scheduleRepository;
    private final AppointmentRepository appointmentRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() == 0) {
            log.info("Database is empty. Loading test data...");
            initializeTestData();
            log.info("✅ Test data loaded successfully!");
            log.info("📧 Test credentials:");
            log.info("   Patient: arman@example.kz / password123");
            log.info("   Admin: admin@clinic.kz / password123");
        } else {
            log.info("Database already contains data. Skipping initialization.");
        }
    }

    private void initializeTestData() {
        LocalDateTime now = LocalDateTime.now();
        log.info("Generating test data for date: {}", now.toLocalDate());

        User patient1 = createUser("arman@example.kz", "Arman Serikov", "+77011112233", Role.ROLE_PATIENT);
        User patient2 = createUser("ainur.b@example.kz", "Ainur Bolatova", "+77022223344", Role.ROLE_PATIENT);
        User patient3 = createUser("ruslan99@example.kz", "Ruslan Akhmetov", "+77053334455", Role.ROLE_PATIENT);
        User patient4 = createUser("dinara_m@example.kz", "Dinara Muratova", "+77074445566", Role.ROLE_PATIENT);
        User patient5 = createUser("erik.z@example.kz", "Erik Zhumabekov", "+77475556677", Role.ROLE_PATIENT);
        User patient6 = createUser("saule.k@example.kz", "Saule Kassenova", "+77086667788", Role.ROLE_PATIENT);
        User patient7 = createUser("timur.a@example.kz", "Timur Aliyev", "+77777778899", Role.ROLE_PATIENT);
        User patient8 = createUser("galiya.o@example.kz", "Galiya Ospanova", "+77018889900", Role.ROLE_PATIENT);
        User patient9 = createUser("azamat.t@example.kz", "Azamat Talgatov", "+77029990011", Role.ROLE_PATIENT);
        User patient10 = createUser("zhanar.d@example.kz", "Zhanar Dospanova", "+77051010101", Role.ROLE_PATIENT);
        User patient11 = createUser("marat.s@example.kz", "Marat Sadykov", "+77061112233", Role.ROLE_PATIENT);
        User patient12 = createUser("saltanat.y@example.kz", "Saltanat Yermek", "+77062223344", Role.ROLE_PATIENT);
        User patient13 = createUser("askar.n@example.kz", "Askar Nurlan", "+77063334455", Role.ROLE_PATIENT);
        User patient14 = createUser("aliya.k@example.kz", "Aliya Kydyr", "+77064445566", Role.ROLE_PATIENT);
        User patient15 = createUser("dastan.p@example.kz", "Dastan Pirmat", "+77065556677", Role.ROLE_PATIENT);
        User patient16 = createUser("meruert.i@example.kz", "Meruert Iskak", "+77066667788", Role.ROLE_PATIENT);
        User patient17 = createUser("sanzhar.e@example.kz", "Sanzhar Ermek", "+77067778899", Role.ROLE_PATIENT);
        User patient18 = createUser("aigerim.z@example.kz", "Aigerim Zhanys", "+77068889900", Role.ROLE_PATIENT);
        User patient19 = createUser("dias.a@example.kz", "Dias Abay", "+77069990011", Role.ROLE_PATIENT);
        User patient20 = createUser("indira.t@example.kz", "Indira Toktar", "+77070010101", Role.ROLE_PATIENT);

        User admin = createUser("admin@clinic.kz", "Aidos Baseke", "+77019999999", Role.ROLE_BRANCH_ADMIN);
        User admin2 = createUser("manager@clinic.kz", "Madina Manager", "+77019999998", Role.ROLE_BRANCH_ADMIN);

        User drSmith = createUser("dr.nurgaliyev@clinic.kz", "Dr. Berik Nurgaliyev", "+77015550001", Role.ROLE_PROVIDER);
        User drJones = createUser("dr.saparova@clinic.kz", "Dr. Aliya Saparova", "+77015550002", Role.ROLE_PROVIDER);
        User drDavis = createUser("dr.isayev@clinic.kz", "Dr. Timur Isayev", "+77015550003", Role.ROLE_PROVIDER);
        User drWilson = createUser("dr.tulegenova@clinic.kz", "Dr. Madina Tulegenova", "+77015550004", Role.ROLE_PROVIDER);
        User drTaylor = createUser("dr.smailov@clinic.kz", "Dr. Olzhas Smailov", "+77015550005", Role.ROLE_PROVIDER);
        User drMukanov = createUser("dr.mukanov@clinic.kz", "Dr. Yerlan Mukanov", "+77015550006", Role.ROLE_PROVIDER);
        User drNurlybek = createUser("dr.nurlybek@clinic.kz", "Dr. Aigerim Nurlybek", "+77015550007", Role.ROLE_PROVIDER);
        User drAkhmet = createUser("dr.akhmet@clinic.kz", "Dr. Ruslan Akhmet", "+77015550008", Role.ROLE_PROVIDER);
        User drSarsembayeva = createUser("dr.sarsembayeva@clinic.kz", "Dr. Dana Sarsembayeva", "+77015550009", Role.ROLE_PROVIDER);
        User drBekbolat = createUser("dr.bekbolat@clinic.kz", "Dr. Kairat Bekbolat", "+77015550010", Role.ROLE_PROVIDER);
        User drKenes = createUser("dr.kenes@clinic.kz", "Dr. Nurlan Kenes", "+77015550011", Role.ROLE_PROVIDER);
        User drYessim = createUser("dr.yessim@clinic.kz", "Dr. Amina Yessim", "+77015550012", Role.ROLE_PROVIDER);

        Clinic centralClinic = createClinic("Dostyk Med Central", "Dostyk Ave 105, Almaty", "8a2a10000000000");
        Clinic eastsideClinic = createClinic("Medeu Health Center", "Gogol St 20, Almaty", "8a2a10000000001");
        Clinic westsideClinic = createClinic("Aksay Wellness", "Tole Bi St 285, Almaty", "8a2a10000000002");
        Clinic northClinic = createClinic("Almaty 1 Medical", "Seifullin Ave 14, Almaty", "8a2a10000000003");
        Clinic southClinic = createClinic("Al-Farabi Point Clinic", "Al-Farabi Ave 19, Almaty", "8a2a10000000004");
        Clinic riversideClinic = createClinic("Riverside Medical Hub", "Nazarbayev Ave 61, Almaty", "8a2a10000000005");
        Clinic familyCareClinic = createClinic("FamilyCare Plus", "Abylai Khan Ave 75, Almaty", "8a2a10000000006");
        Clinic orbitalClinic = createClinic("Orbital Eye & Neuro", "Satpayev St 90, Almaty", "8a2a10000000007");
        Clinic medParkClinic = createClinic("MedPark City", "Sain St 155, Almaty", "8a2a10000000008");

        Provider providerSmith = createProvider(drSmith, centralClinic, "Cardiology");
        Provider providerJones = createProvider(drJones, centralClinic, "Dermatology");
        Provider providerDavis = createProvider(drDavis, eastsideClinic, "General Practice");
        Provider providerWilson = createProvider(drWilson, westsideClinic, "Pediatrics");
        Provider providerTaylor = createProvider(drTaylor, northClinic, "Orthopedics");
        Provider providerMukanov = createProvider(drMukanov, southClinic, "Endocrinology");
        Provider providerNurlybek = createProvider(drNurlybek, eastsideClinic, "Neurology");
        Provider providerAkhmet = createProvider(drAkhmet, northClinic, "Otolaryngology");
        Provider providerSarsembayeva = createProvider(drSarsembayeva, orbitalClinic, "Ophthalmology");
        Provider providerBekbolat = createProvider(drBekbolat, riversideClinic, "Dentistry");
        Provider providerKenes = createProvider(drKenes, familyCareClinic, "Gastroenterology");
        Provider providerYessim = createProvider(drYessim, medParkClinic, "Gynecology");

        Service cardioConsult = createService("Консультация кардиолога", "Первичный осмотр и оценка состояния сердца", 30, 15000.00, providerSmith);
        Service ecgTest = createService("ЭКГ", "Электрокардиограмма", 45, 15000.00, providerSmith);
        Service cardioFollowup = createService("Повторный прием", "Проверка после лечения", 20, 10000.00, providerSmith);

        Service skinConsult = createService("Консультация дерматолога", "Общая оценка состояния кожи", 30, 12000.00, providerJones);
        Service acneTreatment = createService("Лечение акне", "Консультация и план лечения акне", 40, 18000.00, providerJones);
        Service moleScreening = createService("Скрининг родинок", "Скрининг на меланому", 30, 14000.00, providerJones);

        Service generalCheckup = createService("Общий осмотр", "Ежегодное мед. обследование (Check-up)", 30, 10000.00, providerDavis);
        Service vaccination = createService("Вакцинация", "Прививка от гриппа и другие", 15, 5000.00, providerDavis);
        Service minorInjury = createService("Обработка мелких травм", "Лечение порезов, растяжений", 20, 8000.00, providerDavis);

        Service childCheckup = createService("Осмотр педиатра", "Детский медосмотр", 30, 12000.00, providerWilson);
        Service childVaccination = createService("Детская вакцинация", "Плановые прививки для детей", 20, 6000.00, providerWilson);

        Service jointConsult = createService("Консультация ортопеда", "Осмотр при проблемах с суставами", 40, 15000.00, providerTaylor);
        Service sportsInjury = createService("Спортивные травмы", "Лечение спортивных травм", 45, 20000.00, providerTaylor);
        Service fractureCheck = createService("Оценка перелома", "Рентген и осмотр перелома", 30, 12000.00, providerTaylor);

        Service endocrineConsult = createService("Консультация эндокринолога", "Оценка гормонального фона", 35, 16000.00, providerMukanov);
        Service thyroidCheck = createService("Скрининг щитовидной железы", "Осмотр и базовые рекомендации", 30, 14000.00, providerMukanov);

        Service neuroConsult = createService("Консультация невролога", "Диагностика головных болей и невралгии", 40, 17000.00, providerNurlybek);
        Service migrainePlan = createService("Ведение мигрени", "Персональный план терапии", 30, 15000.00, providerNurlybek);

        Service entConsult = createService("Консультация ЛОРа", "Осмотр уха, горла и носа", 30, 13000.00, providerAkhmet);
        Service sinusTreatment = createService("Лечение синусита", "Диагностика и тактика лечения", 35, 14500.00, providerAkhmet);

        Service eyeConsult = createService("Осмотр офтальмолога", "Проверка зрения и глазного дна", 30, 13500.00, providerSarsembayeva);
        Service eyePressure = createService("Измерение глазного давления", "Скрининг глаукомы", 20, 9000.00, providerSarsembayeva);

        Service dentalConsult = createService("Консультация стоматолога", "Осмотр ротовой полости", 25, 10000.00, providerBekbolat);
        Service dentalCleaning = createService("Профессиональная чистка", "Удаление зубного налета", 45, 18000.00, providerBekbolat);

        Service gastroConsult = createService("Консультация гастроэнтеролога", "Диагностика ЖКТ", 35, 15500.00, providerKenes);
        Service refluxCare = createService("Лечение рефлюкса", "Подбор терапии ГЭРБ", 30, 14500.00, providerKenes);

        Service gynConsult = createService("Консультация гинеколога", "Плановый женский осмотр", 35, 16000.00, providerYessim);
        Service womenScreen = createService("Женский чек-ап", "Скрининг и профилактика", 40, 19000.00, providerYessim);

        for (DayOfWeek day : new DayOfWeek[]{DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY}) {
            createSchedule(providerSmith, day, "09:00", "17:00", "12:00", "13:00");
        }

        createSchedule(providerJones, DayOfWeek.MONDAY, "10:00", "18:00", "13:00", "14:00");
        createSchedule(providerJones, DayOfWeek.WEDNESDAY, "10:00", "18:00", "13:00", "14:00");
        createSchedule(providerJones, DayOfWeek.FRIDAY, "10:00", "18:00", "13:00", "14:00");

        for (DayOfWeek day : new DayOfWeek[]{DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY}) {
            createSchedule(providerDavis, day, "08:00", "16:00", "12:00", "13:00");
        }

        for (DayOfWeek day : new DayOfWeek[]{DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY}) {
            createSchedule(providerWilson, day, "09:00", "17:00", "13:00", "14:00");
        }

        for (DayOfWeek day : new DayOfWeek[]{DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY}) {
            createSchedule(providerTaylor, day, "10:00", "19:00", "14:00", "15:00");
        }

        for (DayOfWeek day : new DayOfWeek[]{DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY}) {
            createSchedule(providerMukanov, day, "09:00", "16:00", "12:30", "13:00");
        }
        for (DayOfWeek day : new DayOfWeek[]{DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.SATURDAY}) {
            createSchedule(providerNurlybek, day, "10:00", "18:00", "13:00", "14:00");
        }
        for (DayOfWeek day : new DayOfWeek[]{DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY}) {
            createSchedule(providerAkhmet, day, "09:30", "17:30", "13:00", "14:00");
        }
        for (DayOfWeek day : new DayOfWeek[]{DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY}) {
            createSchedule(providerSarsembayeva, day, "10:00", "18:00", "13:30", "14:00");
        }
        for (DayOfWeek day : new DayOfWeek[]{DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY}) {
            createSchedule(providerBekbolat, day, "09:00", "17:00", "12:00", "13:00");
        }
        for (DayOfWeek day : new DayOfWeek[]{DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY}) {
            createSchedule(providerKenes, day, "10:00", "18:00", "13:00", "14:00");
        }
        for (DayOfWeek day : new DayOfWeek[]{DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY}) {
            createSchedule(providerYessim, day, "09:00", "17:00", "12:30", "13:30");
        }

        createAppointment(patient1, providerSmith, centralClinic, cardioConsult,
                getNextWorkingDateTime(now, 1, 10, 0), 30,
                AppointmentStatus.CONFIRMED, "Первичный визит: жалобы на сердце");

        createAppointment(patient2, providerSmith, centralClinic, ecgTest,
                getNextWorkingDateTime(now, 1, 11, 0), 45,
                AppointmentStatus.CONFIRMED, "Запись на ЭКГ");

        createAppointment(patient3, providerJones, centralClinic, skinConsult,
                getNextWorkingDateTime(now, 1, 14, 0), 30,
                AppointmentStatus.PENDING, "Сыпь на коже");

        createAppointment(patient4, providerDavis, eastsideClinic, generalCheckup,
                getNextWorkingDateTime(now, 1, 9, 0), 30,
                AppointmentStatus.CONFIRMED, "Ежегодный осмотр");

        createAppointment(patient5, providerWilson, westsideClinic, childCheckup,
                getNextWorkingDateTime(now, 1, 15, 0), 30,
                AppointmentStatus.CONFIRMED, "Плановый осмотр ребенка");

        createAppointment(patient6, providerTaylor, northClinic, jointConsult,
                getNextWorkingDateTime(now, 2, 11, 0), 40,
                AppointmentStatus.CONFIRMED, "Боли в колене");

        createAppointment(patient7, providerSmith, centralClinic, cardioFollowup,
                getNextWorkingDateTime(now, 2, 14, 30), 20,
                AppointmentStatus.PENDING, "Повторный прием после ЭКГ");

        createAppointment(patient8, providerJones, centralClinic, acneTreatment,
                getNextWorkingDateTime(now, 2, 15, 30), 40,
                AppointmentStatus.CONFIRMED, "Процедура лечения акне");

        createAppointment(patient9, providerDavis, eastsideClinic, vaccination,
                getNextWorkingDateTime(now, 2, 10, 0), 15,
                AppointmentStatus.CONFIRMED, "Вакцинация от гриппа");

        createAppointment(patient10, providerWilson, westsideClinic, childVaccination,
                getNextWorkingDateTime(now, 3, 10, 30), 20,
                AppointmentStatus.PENDING, "Прививка АКДС");

        createAppointment(patient1, providerDavis, eastsideClinic, minorInjury,
                getNextWorkingDateTime(now, 3, 13, 0), 20,
                AppointmentStatus.CONFIRMED, "Растяжение связок голеностопа");

        createAppointment(patient2, providerTaylor, northClinic, sportsInjury,
                getNextWorkingDateTime(now, 3, 16, 0), 45,
                AppointmentStatus.CONFIRMED, "Травма после бега");

        createAppointment(patient3, providerSmith, centralClinic, cardioConsult,
                getNextWorkingDateTime(now, 4, 9, 30), 30,
                AppointmentStatus.PENDING, "Боли в груди");

        createAppointment(patient4, providerJones, centralClinic, moleScreening,
                getNextWorkingDateTime(now, 4, 11, 0), 30,
                AppointmentStatus.CONFIRMED, "Проверка родинок");

        createAppointment(patient5, providerTaylor, northClinic, fractureCheck,
                getNextWorkingDateTime(now, 4, 15, 0), 30,
                AppointmentStatus.CONFIRMED, "Подозрение на перелом, нужен рентген");

        createAppointment(patient6, providerSmith, centralClinic, ecgTest,
                getNextWorkingDateTime(now, 5, 10, 0), 45,
                AppointmentStatus.PENDING, "Плановое ЭКГ");

        createAppointment(patient7, providerDavis, eastsideClinic, generalCheckup,
                getNextWorkingDateTime(now, 5, 14, 0), 30,
                AppointmentStatus.CONFIRMED, "Справка 075/у");

        createAppointment(patient8, providerWilson, westsideClinic, childCheckup,
                getNextWorkingDateTime(now, 5, 11, 30), 30,
                AppointmentStatus.CONFIRMED, "Осмотр в 6 месяцев");

        createAppointment(patient9, providerTaylor, northClinic, jointConsult,
                getNextWorkingDateTime(now, 7, 12, 0), 40,
                AppointmentStatus.PENDING, "Боли в плечевом суставе");

        createAppointment(patient10, providerJones, centralClinic, skinConsult,
                getNextWorkingDateTime(now, 7, 16, 0), 30,
                AppointmentStatus.CONFIRMED, "Аллергическая реакция на коже");

        createAppointment(patient11, providerMukanov, southClinic, endocrineConsult,
                getNextWorkingDateTime(now, 6, 10, 0), 35,
                AppointmentStatus.PENDING, "Проверка уровня сахара");
        createAppointment(patient12, providerMukanov, southClinic, thyroidCheck,
                getNextWorkingDateTime(now, 8, 11, 30), 30,
                AppointmentStatus.CONFIRMED, "Усталость и подозрение на гипотиреоз");

        createAppointment(patient13, providerNurlybek, eastsideClinic, neuroConsult,
                getNextWorkingDateTime(now, 6, 15, 0), 40,
                AppointmentStatus.CONFIRMED, "Частые головные боли");
        createAppointment(patient14, providerNurlybek, eastsideClinic, migrainePlan,
                getNextWorkingDateTime(now, 9, 10, 30), 30,
                AppointmentStatus.PENDING, "Подбор терапии мигрени");

        createAppointment(patient15, providerAkhmet, northClinic, entConsult,
                getNextWorkingDateTime(now, 8, 9, 30), 30,
                AppointmentStatus.CONFIRMED, "Боль в горле");
        createAppointment(patient16, providerAkhmet, northClinic, sinusTreatment,
                getNextWorkingDateTime(now, 10, 14, 0), 35,
                AppointmentStatus.PENDING, "Заложенность носа и синусит");

        createAppointment(patient17, providerSarsembayeva, orbitalClinic, eyeConsult,
                getNextWorkingDateTime(now, 6, 11, 0), 30,
                AppointmentStatus.CONFIRMED, "Плановая проверка зрения");
        createAppointment(patient18, providerSarsembayeva, orbitalClinic, eyePressure,
                getNextWorkingDateTime(now, 9, 12, 30), 20,
                AppointmentStatus.PENDING, "Контроль внутриглазного давления");

        createAppointment(patient19, providerBekbolat, riversideClinic, dentalConsult,
                getNextWorkingDateTime(now, 7, 10, 0), 25,
                AppointmentStatus.CONFIRMED, "Кариес, первичный осмотр");
        createAppointment(patient20, providerBekbolat, riversideClinic, dentalCleaning,
                getNextWorkingDateTime(now, 11, 15, 0), 45,
                AppointmentStatus.PENDING, "Плановая чистка зубов");

        createAppointment(patient11, providerKenes, familyCareClinic, gastroConsult,
                getNextWorkingDateTime(now, 10, 10, 30), 35,
                AppointmentStatus.CONFIRMED, "Боли в желудке");
        createAppointment(patient12, providerKenes, familyCareClinic, refluxCare,
                getNextWorkingDateTime(now, 12, 16, 0), 30,
                AppointmentStatus.PENDING, "Изжога и дискомфорт после еды");

        createAppointment(patient13, providerYessim, medParkClinic, gynConsult,
                getNextWorkingDateTime(now, 9, 9, 0), 35,
                AppointmentStatus.CONFIRMED, "Плановый профилактический осмотр");
        createAppointment(patient14, providerYessim, medParkClinic, womenScreen,
                getNextWorkingDateTime(now, 12, 13, 0), 40,
                AppointmentStatus.PENDING, "Годовой женский check-up");

        log.info("Created 34 appointments spanning from {} to {}",
                now.plusDays(1).toLocalDate(),
                now.plusDays(12).toLocalDate());
    }

    private LocalDateTime getNextWorkingDateTime(LocalDateTime base, int daysToAdd, int hour, int minute) {
        return base.plusDays(daysToAdd)
                .withHour(hour)
                .withMinute(minute)
                .withSecond(0)
                .withNano(0);
    }

    private User createUser(String email, String fullName, String phone, Role role) {
        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode("password123"));
        user.setFullName(fullName);
        user.setPhone(phone);
        user.setRole(role);
        return userRepository.save(user);
    }

    private Clinic createClinic(String name, String address, String h3Index) {
        Clinic clinic = new Clinic();
        clinic.setName(name);
        clinic.setAddress(address);
        clinic.setH3Index(h3Index);
        clinic.setStatus("ACTIVE");
        return clinicRepository.save(clinic);
    }

    private Provider createProvider(User user, Clinic clinic, String specialty) {
        Provider provider = new Provider();
        provider.setUser(user);
        provider.setClinic(clinic);
        provider.setSpecialty(specialty);
        return providerRepository.save(provider);
    }

    private Service createService(String name, String description, int duration, double price, Provider provider) {
        Service service = new Service();
        service.setName(name);
        service.setDescription(description);
        service.setDurationMinutes(duration);
        service.setPrice(BigDecimal.valueOf(price));
        service.setProvider(provider);
        service.setIsActive(true);
        return serviceRepository.save(service);
    }

    private Schedule createSchedule(Provider provider, DayOfWeek day, String start, String end, String breakStart, String breakEnd) {
        Schedule schedule = new Schedule();
        schedule.setProvider(provider);
        schedule.setDayOfWeek(day);
        schedule.setStartTime(LocalTime.parse(start));
        schedule.setEndTime(LocalTime.parse(end));
        schedule.setBreakStart(LocalTime.parse(breakStart));
        schedule.setBreakEnd(LocalTime.parse(breakEnd));
        return scheduleRepository.save(schedule);
    }

    private Appointment createAppointment(User patient, Provider provider, Clinic clinic, Service service,
                                          LocalDateTime startTime, int duration, AppointmentStatus status, String notes) {
        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setProvider(provider);
        appointment.setClinic(clinic);
        appointment.setService(service);
        appointment.setStartTime(startTime);
        appointment.setEndTime(startTime.plusMinutes(duration));
        appointment.setStatus(status);
        appointment.setNotes(notes);
        return appointmentRepository.save(appointment);
    }
}
