# BlogApp — Layihə Təqdimatı (Ana Sənəd)

Bu sənəd BlogApp layihəsini müəllimə izah etmək üçün lazım olan bütün mövzuları sadə dildə izah edir. Məqsəd — hər bir anlayışı özün başa düşüb, öz sözlərinlə danışa bilməkdir.

---

## 1. BlogApp nədir?

BlogApp — sadə bir blog saytıdır. İnsanlar bura daxil olub yazı (post) oxuya bilir, yazılara şərh (comment) yaza bilir. Qeydiyyatdan keçib giriş edən istifadəçilər isə öz yazılarını yaza, redaktə edə və silə bilirlər.

Saytda iki cür istifadəçi var:
- **Admin** — bütün yazıları və şərhləri idarə edə bilir (özününkü olmasa belə)
- **Qonaq (Guest)** — yalnız öz yazılarını və şərhlərini idarə edə bilir

## 2. Layihənin məqsədi nədir?

Bu layihə real bir veb tətbiqin necə qurulduğunu göstərmək üçün hazırlanıb: istifadəçi qeydiyyatı, giriş sistemi, rol əsaslı icazələr, verilənlər bazası ilə əlaqə, formaların doğrulanması (validation) və təhlükəsizlik — bir "final project" üçün lazım olan bütün əsas hissələr burada var.

## 3. Niyə Spring Boot?

Spring Boot — Java dilində veb tətbiq yazmaq üçün ən çox istifadə olunan framework-dür. Onun üstünlüyü ondadır ki, çoxlu "hazır" konfiqurasiyanı özü edir — sən server qurmaqla, URL-ləri əl ilə idarə etməklə vaxt itirmirsən, birbaşa biznes məntiqinə (yəni "nə etməli" hissəsinə) fokuslana bilirsən. Spring Boot həm web tərəfini (controller-lər), həm verilənlər bazası tərəfini (JPA), həm də təhlükəsizlik tərəfini (Spring Security) bir yerdə idarə edir.

## 4. Niyə Thymeleaf?

Thymeleaf — server tərəfində HTML səhifələri "dinamik" hazırlamaq üçün istifadə olunan şablon (template) mühərrikidir. Yəni server verilənlər bazasından məlumat çıxarır (məsələn, bütün postları), sonra bu məlumatı HTML-in içinə "yerləşdirir" və istifadəçiyə hazır səhifə göndərir. Bunu React/Angular kimi frontend framework-lərdən fərqləndirən odur ki, bütün render server tərəfində baş verir — brauzerdə ayrıca JavaScript tətbiqi işləmir.

## 5. Niyə PostgreSQL?

PostgreSQL — açıq mənbəli (pulsuz), güclü və etibarlı bir relational verilənlər bazasıdır. Layihədə istifadəçilər, rollar, yazılar və şərhlər arasında əlaqələr (relationships) olduğu üçün relational bir baza məntiqli seçimdir — cədvəllər arasında "foreign key" ilə əlaqə qurmaq mümkündür.

## 6. Maven nə üçün istifadə olunur?

Maven — layihənin "quraşdırıcısıdır" (build tool). O, iki əsas iş görür:
1. Layihənin ehtiyac duyduğu bütün kitabxanaları (dependency) avtomatik yükləyir (məsələn, Spring, Hibernate, PostgreSQL driver).
2. Kodu compile edir, testləri işə salır və hazır `.jar` faylı yaradır ki, tətbiqi işə sala biləsən.

`pom.xml` faylında bütün bu asılılıqlar (dependencies) siyahı şəklində yazılıb.

---

## 7. Spring Security necə işləyir?

Spring Security — tətbiqin "gözətçisidir". O, hər gələn sorğunu (request) yoxlayır: "Bu istifadəçi giriş edibmi? Bu səhifəyə baxmaq icazəsi varmı?" Layihədə bu belə qurulub (`WebSpringSecurity.java` faylında):

- `/`, `/post/**`, `/register/**`, `/login`, `/page/search` — hər kəs üçün açıqdır (login tələb olunmur)
- `/admin/**` — yalnız ADMIN və ya GUEST rolu olan (yəni giriş etmiş) istifadəçilər üçündür
- Qalan hər şey — giriş tələb edir

Giriş forması vasitəsilə (`/login`) istifadəçi email və şifrəsini yazır, Spring Security bunu yoxlayır və uğurlu olarsa `/admin/posts` səhifəsinə yönləndirir.

## 8. Authentication nədir?

Authentication — "Sən kimsən?" sualının cavabıdır. Yəni istifadəçinin kimliyini təsdiqləmə prosesidir. Layihədə bu, email + şifrə ilə giriş formasıdır. İstifadəçi düzgün email/şifrə yazanda sistem "bu, doğrudan da bu adamdır" deyə təsdiqləyir və ona bir sessiya (session) verir.

## 9. Authorization nədir?

Authorization — "Sənə bunu etməyə icazə varmı?" sualının cavabıdır. Authentication-dan SONRA gəlir. Yəni sən kim olduğunu artıq sübut etmisən (login etmisən), amma indi sistem yoxlayır ki, sənin ROLE-un (rolun) bu əməliyyatı etməyə kifayətdirmi. Məsələn: giriş etmiş bir GUEST istifadəçi başqasının postunu silməyə çalışsa, sistem bunu qadağan edir (403 xətası) — bu, authorization-dur.

## 10. ROLE_ADMIN və ROLE_GUEST fərqi nədir?

- **ROLE_ADMIN** — bütün istifadəçilərin bütün postlarını və şərhlərini görə, redaktə edə və silə bilər.
- **ROLE_GUEST** — yalnız ÖZÜNÜN yaratdığı postları və (öz postlarına yazılan) şərhləri idarə edə bilər. Başqasının postuna girməyə çalışsa, sistem ona icazə vermir.

Qeydiyyatdan keçən HƏR yeni istifadəçi avtomatik ROLE_GUEST alır. Sistemdə əvvəlcədən (tətbiq ilk dəfə işə düşəndə) bir default ADMIN hesabı da avtomatik yaradılır ki, admin panelinə giriş mümkün olsun.

## 11. BCrypt nədir?

BCrypt — şifrələri verilənlər bazasında "açıq mətn" (plain text) şəklində DEYİL, hash formasında saxlamaq üçün istifadə olunan bir alqoritmdir. Yəni istifadəçi "12345" şifrəsini yazanda, baza bunu "12345" kimi yox, mənasız uzun bir hərf-rəqəm qarışığı kimi saxlayır. Bu hash-dən geriyə şifrəni "oxumaq" mümkün deyil — yalnız yoxlamaq mümkündür (istifadəçi giriş edəndə yazdığı şifrəni yenidən hash edib bazadakı hash ilə müqayisə edirlər). Bu, verilənlər bazası oğurlansa belə, real şifrələrin açılmamasını təmin edir.

## 12. CSRF nədir və layihədə necə qorunur?

CSRF (Cross-Site Request Forgery) — bir hücum növüdür. Fikir belədir: sən bir saytda (məsələn BlogApp-da) giriş etmisən (sessiyan aktivdir). Sonra başqa, zərərli bir sayta daxil olursan, o sayt gizlicə sənin adından BlogApp-a bir sorğu göndərir (məsələn "postu sil" sorğusu) — sən bunu heç bilmirsən, amma brauzerin sənin cookie-lərini avtomatik göndərir və BlogApp bunu "əsl sən" zənn edir.

Qorunma yolu: hər formaya gizli, təsadüfi bir "token" (CSRF token) əlavə olunur. Bu token yalnız əsl BlogApp səhifəsindən gələn formalarda olur. Zərərli sayt bu token-i bilə bilmədiyi üçün onun göndərdiyi sorğu rədd edilir. Spring Security bunu avtomatik idarə edir, Thymeleaf isə formalara bu token-i özü əlavə edir (`th:action` istifadə edən hər formaya).

## 13. XSS nədir?

XSS (Cross-Site Scripting) — zərərli istifadəçinin form vasitəsilə JavaScript kodu daxil etməyə çalışdığı hücumdur (məsələn şərh yazanda `<script>` yazmaq). Thymeleaf, `th:text` istifadə edərkən mətni avtomatik "escape" edir — yəni `<script>` kimi işarələri təhlükəsiz mətnə çevirir, brauzer onu kod kimi işə salmır. Yalnız `th:utext` (post content üçün istifadə olunur, çünki CKEditor-dan HTML formatlı mətn gəlir) bunu etmir — ona görə post content yalnız etibarlı istifadəçilər (giriş etmiş adminlər/qonaqlar) tərəfindən yazıla bilir.

---

## 14. DTO nədir?

DTO (Data Transfer Object) — formalardan gələn və ya səhifəyə göndərilən "sadə" datanı təmsil edən sinifdir. Məsələn `PostDto`, `CommentDto`. Bunları verilənlər bazası Entity-lərindən (`Post`, `Comment`) ayırırıq ki, forma sahələri ilə baza cədvəli bir-birinə "sərt bağlı" olmasın — DTO-da yalnız formaya lazım olan sahələr olur, validasiya qaydaları (`@NotEmpty`, `@Email` və s.) da DTO üzərində yazılır.

## 15. Mapper nə edir?

Mapper (`PostMapper`, `CommentMapper`) — Entity-ni DTO-ya, DTO-nu isə Entity-yə çevirən köməkçi sinifdir. Məsələn `PostMapper.mapToPostDto(post)` — verilənlər bazasından gələn `Post` obyektini `PostDto`-ya çevirir ki, bunu HTML səhifəsinə göndərmək rahat olsun.

## 16. Controller nə edir?

Controller (`PostController`, `CommentController`, `AuthController`, `BlogController`) — istifadəçidən gələn HTTP sorğularını (URL-ə klik, form submit) qəbul edir. Controller özü "iş" görmür — o, sadəcə sorğunu qəbul edib müvafiq Service-ə ötürür, sonra nəticəni hansı HTML səhifəsinin göstəriləcəyinə qərar verir.

## 17. Service nə edir?

Service (`PostService`, `CommentService`, `UserService`) — əsl "biznes məntiqi" burada yerləşir. Məsələn "yeni post yaratmaq" — kim yaradır, URL necə formalaşdırılır, əgər eyni adlı post varsa nə etməli — bu qərarlar Service qatında verilir. Controller yalnız Service-i çağırır.

## 18. Repository nə edir?

Repository (`PostRepository`, `CommentRepository`, `UserRepository`, `RoleRepository`) — verilənlər bazası ilə "danışan" qatdır. Spring Data JPA bu interfeysləri avtomatik implementasiya edir — sən sadəcə metod adını yazırsan (məsələn `findByEmail(String email)`), Spring özü bunun üçün SQL sorğusu yaradır.

## 19. JPA/Hibernate nə edir?

JPA (Java Persistence API) — Java obyektlərini (Entity-ləri) verilənlər bazası cədvəlləri ilə əlaqələndirmək üçün standartdır. Hibernate isə bu standartı REAL həyata keçirən kitabxanadır (implementasiyadır). Sadə dillə desək: sən Java-da `new Post()` yaradıb `.save()` çağıranda, Hibernate arxa planda avtomatik `INSERT INTO posts...` SQL sorğusunu yazır və işə salır — sən özün SQL yazmırsan.

## 20. Entity-lərin əlaqələri necədir?

- **User ↔ Role** — Many-to-Many (bir istifadəçinin birdən çox rolu ola bilər, bir rol da birdən çox istifadəçidə ola bilər). Bu əlaqə `user_roles` adlı ayrıca "körpü" cədvəli ilə saxlanılır.
- **Post → User** — Many-to-One (bir istifadəçi çoxlu post yaza bilər, amma hər post yalnız bir istifadəçiyə aiddir) — `createdBy` sahəsi.
- **Post → Comment** — One-to-Many (bir postun çoxlu şərhi ola bilər). Post silinəndə onun bütün şərhləri də avtomatik silinir (cascade).

---

## 21. Post CRUD necə işləyir?

CRUD = Create, Read, Update, Delete (Yarat, Oxu, Yenilə, Sil).

- **Create** — `/admin/posts/newpost` səhifəsində forma doldurulur, `POST /admin/posts` ilə göndərilir. Başlıqdan avtomatik URL (slug) yaradılır (məsələn "Mənim İlk Yazım" → "menim-ilk-yazim").
- **Read** — `/admin/posts` bütün (admin üçün) və ya öz (guest üçün) yazıları göstərir; `/post/{url}` isə hər kəsə açıq tək-yazı səhifəsidir.
- **Update** — `/admin/posts/{id}/edit` səhifəsində köhnə məlumat formaya doldurulur, dəyişiklik edilib göndərilir. Orijinal müəllif və URL dəyişmir — yalnız başlıq/məzmun yenilənir.
- **Delete** — düymə basılanda təsdiq sorğusu çıxır, sonra POST sorğusu ilə silinir (əvvəllər bu, sadə link idi, indi CSRF-qorunmalı formadır).

## 22. Comment sistemi necə işləyir?

Hər kəs (giriş etmədən belə) bir postun altında ad, email və mətn yazaraq şərh əlavə edə bilər. Şərh yazılan kimi həmin posta bağlanır (`Comment.post` sahəsi ilə). Admin bütün şərhləri görə və silə bilir, adi istifadəçi isə yalnız ÖZ postlarına yazılan şərhləri görüb silə bilir.

## 23. Search necə işləyir?

Axtarış sahəsinə söz yazılanda (`/page/search?query=...`), sistem verilənlər bazasında bütün postların BAŞLIĞI və QISA TƏSVİRİ arasında bu sözü axtarır (böyük/kiçik hərf fərqi olmadan) və uyğun gələnləri göstərir.

## 24. IDOR qorunması necə həll olunub?

IDOR (Insecure Direct Object Reference) — istifadəçinin URL-də ID-ni dəyişərək (məsələn `/admin/posts/5/edit` → `/admin/posts/8/edit`) başqasının məlumatına icazəsiz çatmaq cəhdidir. Layihədə bu, Service qatında "sahiblik yoxlaması" ilə həll olunub: hər redaktə/silmə/baxma əməliyyatından əvvəl sistem yoxlayır — "bu postun sahibi elə bu istifadəçidirmi, YOXSA bu adam ADMIN-dirmi?" Əgər ikisi də deyilsə, 403 (qadağandır) xətası qaytarılır.

## 25. Validation necə işləyir?

Formalardakı hər sahə üzərinə "qayda" (annotation) yazılıb: `@NotEmpty` (boş ola bilməz), `@Email` (düzgün email formatında olmalı), `@Size(min=6)` (şifrə minimum 6 simvol olmalı). İstifadəçi formu səhv doldurub göndərəndə, Spring bunu avtomatik yoxlayır və səhv olan sahələrin altında qırmızı mətnlə xəbərdarlıq göstərir — səhifə yenidən yüklənmir, məlumat itmir.

## 26. Database necə qurulub?

5 cədvəl var: `users`, `roles`, `user_roles` (körpü cədvəli), `posts`, `comments`. Tətbiq işə düşəndə (`spring.jpa.hibernate.ddl-auto=update`) Hibernate bu cədvəlləri avtomatik yaradır/yeniləyir — əl ilə SQL yazmaq lazım deyil. Əlavə olaraq, tətbiq ilk dəfə işə düşəndə xüsusi bir kod parçası (`DataInitializer`) ROLE_ADMIN və ROLE_GUEST sətirlərini, həmçinin bir default admin hesabı yaradır ki, sistemə ilk dəfə giriş mümkün olsun.

## 27. UI necə qurulub?

Bütün səhifələr Thymeleaf HTML şablonları və Bootstrap 5 CSS framework-ü ilə hazırlanıb. Bootstrap hazır komponentlər verir (kartlar, düymələr, formalar, naviqasiya paneli) ki, sən hər şeyi sıfırdan CSS yazmadan səliqəli görünüş ala biləsən. Post yazma/redaktə səhifələrində CKEditor 5 istifadə olunur — bu, istifadəçiyə Word kimi zəngin mətn redaktoru (qalın, italik, siyahı və s.) təqdim edir.

## 28. Responsive design necə həll olunub?

Bootstrap-ın "grid" sistemi (`row`, `col-12`, `col-md-*`) istifadə olunur ki, səhifə həm böyük ekranda (desktop), həm kiçik ekranda (mobil) düzgün görünsün. Məsələn bir sütun mobil-də tam eni tutur (`col-12`), amma masaüstündə daha kiçik yer tutur (`col-md-9`). Naviqasiya paneli mobil-də "hamburger" düyməsinə çevrilir. Cədvəllər (admin panelində) mobil ekranda öz daxilində üfüqi sürüşə bilir ki, bütün səhifə yamaşmasın (`table-responsive`).

## 29. Testlər necə aparılıb?

İki cür test var:
1. **Unit testlər** (Mockito ilə) — Service qatındakı funksiyaları təcrid olunmuş şəkildə yoxlayır (məsələn "guest başqasının postunu silə bilməməlidir").
2. **İnteqrasiya testləri** (MockMvc ilə) — real HTTP sorğusu kimi simulyasiya edir (login, qeydiyyat, post yaratma və s.) və H2 (yaddaşda işləyən test bazası) istifadə edir ki, real PostgreSQL-ə ehtiyac olmasın.

Cəmi 35 avtomatik test var və bunlardan başqa, tətbiq real PostgreSQL bazasına qarşı əl ilə (canlı server, brauzer/curl sorğuları ilə) də sınaqdan keçirilib.

## 30. Layihədə hansı problemlər tapılıb və necə düzəldilib?

Ən vacib tapılan problemlər (ətraflı siyahı `docs/final-audit-report.md`-də var):

- Qeydiyyat sistemi ümumiyyətlə işləmirdi (rol cədvəli boş idi) — avtomatik rol/admin yaratma əlavə edildi.
- Şərh yazma real bazada 500 xəta verirdi (Hibernate-in "böyük obyekt" (CLOB) rejimi problemi) — düzəldildi.
- Anonim istifadəçilər axtarış və şərh yaza bilmirdi (təhlükəsizlik qaydası səhv idi) — düzəldildi.
- İstənilən xəta (məsələn mövcud olmayan post) istifadəçini login səhifəsinə atırdı — düzəldildi.
- IDOR boşluğu (başqasının postunu ID ilə redaktə/silmək mümkün idi) — sahiblik yoxlaması əlavə edildi.
- CSRF qorunması tamamilə söndürülmüşdü — aktivləşdirildi.
- Hər qeydiyyatdan keçən avtomatik ADMIN olurdu — indi GUEST olur.

---

*Bu sənəd BlogApp-ın hazırkı vəziyyətini əks etdirir və `docs/presentation-script.md`, `docs/presentation-questions.md`, `docs/demo-flow.md`, `docs/final-audit-report.md` sənədləri ilə birlikdə istifadə olunmalıdır.*
