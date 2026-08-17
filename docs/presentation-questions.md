# BlogApp — Müəllimin Verə Biləcəyi Suallar və Cavablar

Bu sənəddə müəllimin təqdimatdan sonra verə biləcəyi ehtimal olunan suallar və hər birinə sadə, düzgün cavab var. Cavabları əzbərləmə — məntiqini başa düş, öz sözlərinlə de.

---

## Ümumi suallar

**S: BlogApp nədir, bir cümlə ilə de?**
C: Spring Boot və Thymeleaf ilə yazılmış, PostgreSQL istifadə edən, istifadəçilərin blog yazısı yaza və şərh yaza bildiyi rol-əsaslı bir veb tətbiqdir.

**S: Layihəni tək yazmısan?**
C: Bəli, layihə tək-modul Maven layihəsidir, əlavə mikroservis və ya ayrı frontend tətbiqi yoxdur.

**S: Layihə hansı Java versiyasında yazılıb?**
C: Java 17, Spring Boot 3.1.1 üzərində.

**S: Niyə React və ya Angular istifadə etməmisən?**
C: Çünki layihə server-tərəfli render (Thymeleaf) yanaşması ilə qurulub. Bu, kiçik-orta ölçülü tətbiqlər üçün daha sadədir — ayrıca API yazmağa, CORS problemlərinə və ayrı frontend build sisteminə ehtiyac qalmır.

---

## Texnologiyalar haqqında

**S: Spring Boot nədir?**
C: Java-da veb tətbiq yazmaq üçün framework-dür. Server, verilənlər bazası bağlantısı və təhlükəsizlik kimi hissələri özü hazır konfiqurasiya edir ki, mən birbaşa biznes məntiqinə fokuslana bilim.

**S: Thymeleaf nə üçündür?**
C: Server tərəfində HTML səhifələri dinamik yaratmaq üçün şablon mühərrikidir. Verilənlər bazasından gələn məlumatı HTML-in içinə yerləşdirir.

**S: Niyə PostgreSQL, niyə MySQL yox?**
C: PostgreSQL güclü, pulsuz, açıq mənbəli və relational verilənlər üçün çox etibarlıdır. Layihədə cədvəllər arasında dəqiq əlaqələr olduğu üçün relational baza məntiqlidir. (Qeyd: pom.xml-də MySQL asılılığı da şərh şəklində qalıb, amma istifadə olunmur — layihə PostgreSQL ilə işləyir.)

**S: Maven nə edir?**
C: Layihənin lazım olan bütün kitabxanalarını avtomatik yükləyir, kodu compile edir, testləri işə salır və hazır işlək `.jar` faylı yaradır.

**S: JPA və Hibernate arasındakı fərq nədir?**
C: JPA — Java obyektlərini verilənlər bazası cədvəlləri ilə əlaqələndirmək üçün bir standartdır (interfeys). Hibernate isə bu standartı REAL şəkildə həyata keçirən kitabxanadır. Mən JPA annotasiyaları (@Entity, @OneToMany və s.) yazıram, Hibernate arxa planda SQL yaradır.

---

## Təhlükəsizlik haqqında

**S: Authentication və Authorization arasındakı fərq nədir?**
C: Authentication — "sən kimsən?" sualıdır (giriş, login). Authorization — "sənə bunu etməyə icazə varmı?" sualıdır (rol yoxlanması). Əvvəl authentication olur, sonra authorization.

**S: ROLE_ADMIN və ROLE_GUEST arasında fərq nədir?**
C: Admin bütün istifadəçilərin postlarını/şərhlərini idarə edə bilir, Guest isə yalnız özününkünü. Qeydiyyatdan keçən hər yeni istifadəçi avtomatik Guest olur.

**S: Şifrələr necə saxlanılır?**
C: BCrypt alqoritmi ilə hash edilərək. Açıq mətn şəklində HEÇ VAXT saxlanmır. Hash-dən geriyə əsl şifrəni çıxarmaq mümkün deyil.

**S: CSRF nədir?**
C: Zərərli bir saytın, sənin adından (sənin sessiyanı istifadə edərək) gizli sorğu göndərməyə çalışdığı hücum növüdür. Qorunma üçün hər formada gizli, unikal bir token olur — bu token olmadan sorğu qəbul edilmir.

**S: XSS nədir, necə qarşısı alınıb?**
C: İstifadəçinin form vasitəsilə zərərli JavaScript kodu daxil etməyə çalışdığı hücumdur. Thymeleaf `th:text` istifadə edərkən mətni avtomatik təhlükəsiz formaya çevirir (escape edir), kod kimi işə düşmür.

**S: IDOR nədir və necə qarşısı alınıb?**
C: İstifadəçinin URL-dəki ID-ni dəyişərək başqasının məlumatına icazəsiz çatmaq cəhdidir (məsələn `/admin/posts/5/edit`-i `8`-ə çevirmək). Bunun qarşısı Service qatında "sahiblik yoxlaması" ilə alınıb — sistem hər əməliyyatdan əvvəl yoxlayır ki, bu resurs doğrudan bu istifadəçiyə aiddirmi.

**S: Sən necə əmin oldun ki, CSRF/IDOR qorunması işləyir?**
C: Mən bunu həm avtomatik testlərlə (MockMvc ilə saxta CSRF-siz sorğu göndərib rədd olunduğunu yoxladım), həm də real serverdə əl ilə (bir Guest hesabı ilə başqa istifadəçinin post ID-sinə birbaşa müraciət edərək, 403 nəticəsini gördüm) doğruladım.

---

## Kod strukturu haqqında

**S: DTO nə üçün lazımdır, birbaşa Entity istifadə etmək olmazmı?**
C: Olar, amma yaxşı praktika deyil. DTO formalardan gələn məlumatı Entity-dən ayırır — məsələn DTO-da yalnız formaya lazım olan sahələr və validasiya qaydaları olur, Entity isə birbaşa verilənlər bazası strukturunu əks etdirir. Bu ayırma kodu daha təhlükəsiz və idarə olunası edir.

**S: Controller, Service, Repository arasındakı fərq nədir?**
C: Controller — sorğunu qəbul edir. Service — məntiqi qərarları verir (kim, nə, necə). Repository — verilənlər bazası ilə əlaqə saxlayır. Hər qat öz işini görür, bir-birinin işinə qarışmır.

**S: Entity-lər arasında hansı əlaqələr var?**
C: User ilə Role arasında Many-to-Many (bir istifadəçinin bir neçə rolu ola bilər). Post ilə User arasında Many-to-One (bir istifadəçi çox post yaza bilər). Post ilə Comment arasında One-to-Many (bir postun çox şərhi ola bilər, post silinəndə şərhləri də silinir).

**S: Mapper nə edir, niyə lazımdır?**
C: Entity-ni DTO-ya, DTO-nu Entity-yə çevirir. Bu çevirməni hər yerdə əl ilə təkrar yazmaq əvəzinə bir yerdə saxlayır.

---

## Funksionallıq haqqında

**S: Post yaradanda URL necə formalaşır?**
C: Başlıqdan avtomatik yaradılır — hərflər kiçildilir, boşluqlar tire (-) ilə əvəz olunur. Əgər eyni URL artıq mövcuddursa, sistem avtomatik sona rəqəm əlavə edir (məsələn "-2"), ki iki fərqli post eyni URL-i "əzməsin".

**S: Post redaktə ediləndə URL dəyişirmi?**
C: Xeyr, bilərəkdən dəyişmir — ki, artıq paylaşılmış link işləməyi dayandırmasın. Yalnız başlıq, qısa təsvir və məzmun yenilənir.

**S: Admin başqasının postunu redaktə etsə, müəllif dəyişirmi?**
C: Xeyr. Bu, əvvəllər bir problem idi (admin redaktə edəndə müəllif sakitcə admin-ə dəyişirdi) — mən bunu düzəltdim, indi orijinal müəllif həmişə qorunur.

**S: Şərhi kim silə bilər?**
C: Ya həmin postun sahibi, ya da admin. Başqa heç kim.

**S: Axtarış necə işləyir?**
C: Yazılan söz, bütün postların başlığı və qısa təsviri arasında (böyük-kiçik hərf fərqi olmadan) axtarılır.

---

## Test və keyfiyyət haqqında

**S: Testləri necə yazmısan?**
C: İki cür: Mockito ilə unit testlər (Service qatını təcrid olunmuş yoxlayır) və MockMvc ilə inteqrasiya testləri (real HTTP axınını H2 yaddaş bazası ilə simulyasiya edir). Cəmi 35 test var.

**S: Niyə testlərdə real PostgreSQL yox, H2 istifadə olunub?**
C: H2 yaddaşda işləyən sürətli test bazasıdır — testlər üçün ideal, çünki hər test öz təmiz bazası ilə başlayır və xarici PostgreSQL server tələb etmir. Amma bundan başqa, mən tətbiqi real PostgreSQL-ə qarşı da əl ilə test etdim.

**S: Layihəni necə build/run edirsən?**
C: `./mvnw clean package` ilə build edirəm, `./mvnw test` ilə testləri işə salıram, `./mvnw spring-boot:run` və ya hazır jar faylı ilə (`java -jar target/Blog-0.0.1-SNAPSHOT.jar`) tətbiqi işə salıram.

**S: Nə kimi problemlər tapdın?**
C: Ən əsasları — qeydiyyat sistemi ümumiyyətlə işləmirdi (boş rol cədvəli), şərh yazma real bazada xəta verirdi, IDOR təhlükəsizlik boşluğu var idi, CSRF qorunması söndürülmüşdü. Bunların hamısını tapıb düzəltdim və yenidən test etdim. (Tam siyahı: `docs/final-audit-report.md`)

**S: Layihə production üçün hazırdırmı?**
C: Final project təqdimatı üçün hazırdır — əsas funksionallıq, təhlükəsizlik və testlər işləkdir. Amma real production mühiti üçün əlavə addımlar lazımdır (məsələn HTTPS, real domain, monitoring) — bu layihənin əhatə dairəsindən kənardır.
