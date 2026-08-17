# BlogApp — Final Audit Hesabatı

Bu sənəddə YALNIZ real olaraq yoxlanılmış nəticələr yazılıb. Heç bir nəticə uydurulmayıb və "100% test edildi" kimi əsassız ifadə işlədilməyib. Hesabat, layihənin cari commit-inə (`52150874ade167745f5d3bc5a80ac54c2c7bf53b`, "feat: finalize BlogApp for final project presentation") əsaslanır.

---

## 1. Build nəticəsi

**Əmr:** `./mvnw clean package`
**Nəticə:** ✅ BUILD SUCCESS
**Çıxış:** `target/Blog-0.0.1-SNAPSHOT.jar` (icra oluna bilən jar fayl) uğurla yaradıldı.

## 2. Avtomatlaşdırılmış testlərin nəticəsi

**Əmr:** `./mvnw test`
**Ümumi test sayı:** 35
**Nəticə:** 35/35 PASS, 0 Failures, 0 Errors

| Test sinifi | Test sayı | Nəticə |
|---|---|---|
| `BlogApplicationTests` (Spring context yüklənməsi) | 1 | PASS |
| `BlogIntegrationTest` (MockMvc, real HTTP axını simulyasiyası) | 19 | PASS |
| `PostServiceImplTest` (Mockito, unit) | 8 | PASS |
| `CommentServiceImplTest` (Mockito, unit) | 5 | PASS |
| `UserServiceImplTest` (Mockito, unit) | 2 | PASS |

Testlər H2 (yaddaşda işləyən) verilənlər bazası ilə işləyir (`src/test/resources/application.properties`), real PostgreSQL server tələb etmir.

## 3. Tətbiqin real Postgresə qarşı işə salınması

Tətbiq bu sessiyada Docker ilə qaldırılan real PostgreSQL konteynerinə (`blogapp-postgres`, port 5434) qarşı işə salındı:
- Tətbiq təmiz (boş) baza üzərində uğurla başladı.
- Hibernate cədvəlləri (`users`, `roles`, `user_roles`, `posts`, `comments`) avtomatik yaratdı.
- `DataInitializer` ROLE_ADMIN, ROLE_GUEST rollarını və default admin hesabını (`admin@blog.com`) avtomatik yaratdı.
- Startup zamanı log-larda **0 ERROR** qeydə alındı.

## 4. Real HTTP sorğuları ilə əl ilə (manual) test edilən ssenarilər

Aşağıdakılar `curl` ilə real işləyən serverə qarşı sınaqdan keçirilib (görüntülü brauzer testi deyil — HTTP status kodları və cavab məzmunu yoxlanılıb):

- Ana səhifə, login səhifəsi, register səhifəsi açılması (200)
- Anonim istifadəçinin `/admin/posts`-a girişinin login-ə yönləndirilməsi (302)
- Mövcud olmayan posta baxanda 404 qaytarılması
- Qeydiyyat (register) — uğurlu, avtomatik ROLE_GUEST təyinatı ilə
- Login (həm guest, həm admin hesabı ilə)
- Admin tərəfindən post yaratma
- Postun public səhifədə görünməsi
- Anonim istifadəçinin şərh yaza bilməsi və şərhin dərhal görünməsi
- Axtarış (`/page/search`) nəticələrinin düzgünlüyü
- Guest-in admin panelində YALNIZ öz yazılarını görməsi
- **IDOR testi:** Guest hesabı ilə başqasının post ID-sinə birbaşa müraciət — nəticə: 403 (qadağandır)
- **CSRF testi:** CSRF token olmadan qeydiyyat sorğusu göndərmə — nəticə: yazı əməliyyatı bloklandı (istifadəçi bazada yaranmadı)

Bu ssenarilərin hamısı son doğrulamada **PASS** nəticəsi verib.

## 5. Nə YOXLANILMAYIB (açıq şəkildə bildirilir)

- **Real brauzerdə vizual test edilməyib.** Bu mühitdə Chrome brauzer əlavəsi (extension) qoşulu olmadığı üçün ekran görüntüsü ilə vizual responsive test (desktop/tablet/mobile) aparıla bilmədi. Bunun əvəzinə HTML/CSS statik olaraq təhlil edildi və responsive-la bağlı tapılan konkret problemlər (aşağıda bölmə 7-də) düzəldildi.
- CKEditor-un müxtəlif brauzerlərdə (Firefox, Safari) vizual görünüşü yoxlanılmayıb — yalnız Chrome-based mühitdə server tərəfi test edilib.
- Performans/yük testi (çoxlu paralel istifadəçi) aparılmayıb.
- E-poçt göndərmə, fayl yükləmə kimi funksiyalar layihədə yoxdur, ona görə test edilməyib.

## 6. Tapılan və düzəldilən problemlər (funksionallıq və təhlükəsizlik)

Bunların hər biri real test zamanı (avtomatik test və ya canlı server sorğusu ilə) müəyyən edilib və düzəldildikdən sonra yenidən test edilərək təsdiqlənib:

1. **Qeydiyyat sistemi tamamilə işləmirdi** — `roles` cədvəli boş idi, bu da `NullPointerException`-a səbəb olurdu. Həll: `DataInitializer` komponenti əlavə edildi, tətbiq ilk dəfə işə düşəndə rolları və default admin hesabını avtomatik yaradır.
2. **Qeydiyyat yenə çökürdü (fərqli səbəbdən)** — `User.roles` üzərində `cascade=ALL` mövcud (artıq bazada olan) Role sətrini yenidən "persist" etməyə çalışırdı, bu da `PersistentObjectException` verirdi. Həll: cascade silindi.
3. **Şərh yazma real Postgres-də 500 xətası verirdi** — `@Lob` annotasiyası Hibernate 6 + PostgreSQL kombinasiyasında mətn sahəsini "böyük obyekt" (Large Object) kimi emal etməyə çalışırdı, bu da avtomatik-commit rejimində uğursuz olurdu. Həll: `@Lob` silindi, sahə sadə `TEXT` sütunu kimi saxlanıldı.
4. **Anonim istifadəçilər axtarış və şərh yaza bilmirdi** — təhlükəsizlik qaydalarında `/page/search` və şərh yazma ünvanı açıq (permitAll) siyahısında yox idi. Həll: bu ünvanlar əlavə edildi.
5. **İstənilən xəta anonim istifadəçini login səhifəsinə atırdı** (məsələn mövcud olmayan post) — `/error` ünvanı təhlükəsizlik siyahısında yox idi. Həll: əlavə edildi, indi düzgün 404 səhifəsi göstərilir.
6. **Admin panelinin post siyahısı real serverdə 500 xətası verirdi** — view adı səhv formatda (`/admin/posts` əvvəlində əlavə `/` ilə) qaytarılırdı. Həll: düzəldildi.
7. **IDOR təhlükəsizlik boşluğu** — Guest istifadəçi URL-də ID dəyişərək başqasının postunu/şərhini redaktə, silmə və ya baxa bilirdi. Həll: Service qatında sahiblik yoxlaması əlavə edildi.
8. **Admin başqasının postunu redaktə edəndə müəllif sakitcə admin-ə dəyişirdi.** Həll: orijinal müəllif indi qorunur.
9. **Hər qeydiyyatdan keçən istifadəçiyə avtomatik ROLE_ADMIN verilirdi.** Həll: indi ROLE_GUEST verilir.
10. **CSRF qorunması tamamilə söndürülmüşdü.** Həll: aktivləşdirildi.
11. **Post/şərh silmə əməliyyatları sadə GET link idi** (təhlükəli — tədəfüqi klik/crawler silə bilərdi). Həll: POST formaya çevrildi, təsdiq pəncərəsi əlavə edildi.
12. **Eyni başlıqlı postlar eyni URL-i "əzirdi"** (`NonUniqueResultException` riski). Həll: avtomatik unikal URL yaradılması (-2, -3, ...).
13. **Guest-in "mənim şərhlərim" siyahısı SQL sintaksis xətası verirdi** — native SQL sorğuda `JOIN`-un `ON` şərti yox idi. Həll: düzəldildi.
14. **Blog siyahısında "Read More" linki tamamilə işləmirdi** (Thymeleaf `th:text` link-i "yeyirdi", həm də URL formatı səhv idi). Həll: düzəldildi.
15. **Verilənlər bazası şifrəsi kodda açıq mətn şəklində yazılmışdı.** Həll: environment variable-lara keçirildi.
16. **Debug məqsədli `/check` ünvanı** (daxili təhlükəsizlik məlumatını açıq edirdi) — silindi.

## 7. UI/UX audit zamanı tapılan və düzəldilən problemlər

- `col-md-9`/`col-md-3` sütunları baza `col`/`col-12` olmadan istifadə olunurdu — mobil ekranlarda sütunların düzgün alt-alta düzülməməsi riski var idi. Düzəldildi.
- Şərh formundakı sahələr (ad/email/mətn) heç bir `col` class-ı olmadan `.row` daxilində idi — bu, sahələrin yan-yana sıxışması riski yaradırdı. Düzəldildi.
- Admin panelindəki cədvəllər (`posts`, `comments`) `table-responsive` wrapper-siz idi — mobil ekranda səhifə-səviyyəli üfüqi sürüşmə riski var idi. Düzəldildi.
- Bootstrap 4-dən qalma, Bootstrap 5-də dəstəklənməyən `.input-group-btn` class-ı axtarış formalarında istifadə olunurdu. Silindi.
- `class="text=center"` yazı xətası (başlıq mərkəzləşmirdi). Düzəldildi.
- Post məzmununda (CKEditor-dan gələn HTML) böyük şəkil/cədvəl/uzun söz mobil-də səhifəni genişləndirə bilərdi. Müdafiə edici CSS qaydaları əlavə edildi.

Bu bölmədəki fixlər HTML/CSS-in statik təhlili əsasında edilib (bölmə 5-də qeyd olunduğu kimi, real brauzerdə vizual doğrulama edilməyib).

## 8. Git vəziyyəti

- Bütün dəyişikliklər `52150874ade167745f5d3bc5a80ac54c2c7bf53b` commit-ində (`feat: finalize BlogApp for final project presentation`) saxlanılıb.
- Bu audit hesabatının yazıldığı an source code-da commit-dən sonra HEÇ bir dəyişiklik yoxdur (yalnız `docs/` qovluğuna yeni sənədlər əlavə olunub).

---

**Xülasə:** Build uğurludur, 35 avtomatik test PASS statusundadır, tətbiq real PostgreSQL bazasına qarşı xətasız işə düşür və əsas istifadəçi ssenariləri (qeydiyyat, giriş, post/şərh CRUD, axtarış, IDOR və CSRF qorunması) real HTTP sorğuları ilə doğrulanıb. Real brauzerdə vizual/responsive test bu mühitdə texniki səbəbdən aparıla bilməyib — bunun əvəzinə statik kod audit edilib.
