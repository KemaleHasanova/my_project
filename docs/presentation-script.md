# BlogApp — Təqdimat Danışıq Mətni (Presentation Script)

Bu sənəd, müəllim qarşısında BlogApp layihəsini təqdim edərkən istifadə edəcəyin danışıq mətnidir. Əzbərləmə — bunu OXU, başa düş, sonra öz sözlərinlə danış. Mötərizədə olan qeydlər (*[...]*) sənə nə etməli olduğunu xatırladır (məsələn brauzerdə nə göstərməli olduğunu), onları səsli demə.

---

## 1. Giriş

"Salam, mənim final layihəm BlogApp adlanır. Bu, Spring Boot və Thymeleaf ilə yazılmış, PostgreSQL verilənlər bazası istifadə edən bir blog veb tətbiqidir.

Layihənin əsas fikri sadədir: istifadəçilər qeydiyyatdan keçib giriş edə bilir, öz blog yazılarını yaza, redaktə edə və silə bilirlər. Hər kəs — giriş etməsə belə — yazıları oxuya, axtara və şərh yaza bilir.

Sistemdə iki rol var: **Admin** və **Guest**. Admin bütün istifadəçilərin yazılarını idarə edə bilir, Guest isə yalnız öz yazılarını."

## 2. Niyə bu texnologiyaları seçdim

"Backend üçün Spring Boot istifadə etdim, çünki bu, Java dünyasında ən çox istifadə olunan və sənayedə tanınan framework-dür. Spring Boot mənə hazır bir çərçivə verir — server konfiqurasiyası, verilənlər bazası ilə əlaqə, təhlükəsizlik — hamısı bir yerdə.

Görünüş (UI) tərəfi üçün Thymeleaf istifadə etdim. Thymeleaf server tərəfində HTML yaradır — yəni istifadəçi səhifəyə daxil olanda, server verilənlər bazasından məlumatı çıxarıb birbaşa hazır HTML kimi göndərir.

Verilənlər bazası olaraq PostgreSQL seçdim, çünki güclü, pulsuz və relational (cədvəllər arası əlaqəli) bir sistemdir — mənim layihəmdə istifadəçilər, rollar, postlar və şərhlər arasında dəqiq əlaqələr var, bu da relational baza üçün ideal ssenaridir.

Layihəni idarə etmək üçün Maven istifadə olunub — bu, lazım olan bütün kitabxanaları avtomatik yükləyir və layihəni bir `.jar` faylı kimi build edir."

## 3. Arxitektura — layihə necə qurulub

"Layihə klassik qat-qat (layered) arxitektura ilə qurulub:

- **Controller** — istifadəçidən gələn sorğunu qəbul edir (məsələn 'yeni post yarat' düyməsinə basanda).
- **Service** — əsl məntiq burada baş verir (kim yaradır, hansı qaydalar tətbiq olunur).
- **Repository** — verilənlər bazası ilə danışır. Bunun üçün Spring Data JPA və Hibernate istifadə olunub — mən özüm SQL yazmıram, Hibernate bunu mənim üçün avtomatik edir.
- **Entity** — verilənlər bazasındakı cədvəlləri təmsil edən Java sinifləridir (User, Role, Post, Comment).
- **DTO və Mapper** — forma məlumatlarını (DTO) Entity-lərdən ayırıram, Mapper isə onları bir-birinə çevirir.

Beş cədvəl var: users, roles, user_roles (bu ikisi arasında körpü), posts və comments."

## 4. Təhlükəsizlik (Security) — ən vacib hissə

*[Bu bölmə müəllimin ən çox sual verəcəyi hissədir, diqqətli danış]*

"Təhlükəsizlik üçün Spring Security istifadə etdim. Burada iki əsas anlayış var:

Birincisi — **Authentication**, yəni 'sən kimsən?' sualı. İstifadəçi email və şifrə ilə giriş edir, sistem bunu təsdiqləyir.

İkincisi — **Authorization**, yəni 'sənə bunu etməyə icazə varmı?' sualı. Məsələn giriş etmiş bir Guest istifadəçi başqasının postunu silməyə çalışsa, sistem ona icazə vermir və 403 xətası qaytarır.

Şifrələr bazada açıq mətn kimi YOX, **BCrypt** alqoritmi ilə hash edilərək saxlanılır — yəni baza oğurlansa belə, əsl şifrələr görünmür.

Formaları saxta sorğulardan (CSRF hücumlarından) qorumaq üçün hər formaya gizli bir təhlükəsizlik nişanı (CSRF token) əlavə olunur — bu, Spring Security və Thymeleaf tərəfindən avtomatik idarə olunur.

Bundan başqa, mən **IDOR** adlanan bir boşluğu da bağladım — bu o deməkdir ki, istifadəçi URL-də ID rəqəmini dəyişərək (misal üçün `/admin/posts/5/edit`-i `/admin/posts/8/edit`-ə çevirərək) başqasının postuna keçməyə çalışa bilməsin. Mən Service qatında sahiblik yoxlaması əlavə etdim — sistem hər əməliyyatdan əvvəl yoxlayır ki, bu post/şərh doğrudan da bu istifadəçiyə aiddirmi, ya da o admin-dirmi."

## 5. Post və Comment sistemi

*[Burada brauzerdə demo göstərməyə keçə bilərsən — bax: demo-flow.md]*

"İndi əsas funksionallığı göstərim. Post yaratmaq üçün admin panelinə daxil oluram, başlıq, qısa təsvir və məzmun yazıram — məzmun sahəsi üçün CKEditor adlı zəngin mətn redaktoru istifadə olunur, bu, Word kimi format imkanları verir.

Post yaradılanda, başlıqdan avtomatik bir URL (slug) yaradılır — məsələn 'Mənim İlk Yazım' başlığı 'menim-ilk-yazim' URL-inə çevrilir.

Şərh sistemi isə açıqdır — heç kim giriş etmədən belə bir postun altına ad, email və mətn yazaraq şərh əlavə edə bilər."

## 6. Validasiya və xəta idarəetməsi

"Bütün formalarda validasiya var — məsələn başlıq boş ola bilməz, email düzgün formatda olmalıdır, şifrə minimum 6 simvol olmalıdır. İstifadəçi səhv yazsa, səhifə yenidən yüklənmir, sadəcə səhv olan sahənin altında qırmızı mətnlə izahat göstərilir.

Həmçinin mövcud olmayan bir posta baxmaq istəsən (məsələn səhv URL yazsan), sistem adi 'server xətası' göstərmək əvəzinə səliqəli bir 404 səhifəsi göstərir."

## 7. Responsive dizayn

"UI tərəfi Bootstrap 5 ilə qurulub, bu da səhifənin həm kompüterdə, həm planşetdə, həm də telefonda düzgün görünməsini təmin edir. Naviqasiya paneli kiçik ekranlarda 'hamburger' menyusuna çevrilir, sütunlar mobil ekranda bir-birinin altına düzülür."

## 8. Testlər

"Layihədə 35 avtomatik test var — bunların bir hissəsi Service qatındakı funksiyaları ayrıca yoxlayan unit testlərdir (Mockito ilə), digər hissəsi isə real HTTP sorğularını simulyasiya edən inteqrasiya testləridir (MockMvc ilə). Bundan əlavə, mən tətbiqi real PostgreSQL bazasına qarşı əl ilə də test etdim — login, qeydiyyat, post yaratma, silmə, axtarış kimi bütün əsas ssenariləri canlı serverdə yoxladım."

## 9. Tapılan və düzəldilən problemlər

*[Bu, sənin işinin nə qədər ciddi olduğunu göstərən hissədir — özündən əmin danış]*

"Layihəni test edərkən bir neçə ciddi problem tapdım və düzəltdim. Məsələn: qeydiyyat sistemi əvvəlcə heç işləmirdi, çünki rollar cədvəli bazada boş idi — mən avtomatik rol yaratma sistemi əlavə etdim. Başqa bir problem — şərh yazanda real bazada xəta verirdi, çünki mətn sahəsi səhv formatda təyin olunmuşdu — bunu da düzəltdim. Həmçinin bir təhlükəsizlik boşluğu tapdım — istifadəçi ID-ni dəyişərək başqasının postuna keçə bilirdi — bunu da bağladım."

## 10. Yekun

"Nəticədə, BlogApp — qeydiyyat, giriş, rol əsaslı icazələr, post/şərh idarəetməsi, axtarış, validasiya və təhlükəsizlik baxımından tam işlək bir tətbiqdir. Layihəni build etdim, 35 test uğurla keçdi, tətbiqi real verilənlər bazasına qarşı işə saldım və bütün əsas funksiyaları özüm əl ilə yoxladım.

Təşəkkür edirəm, suallarınızı gözləyirəm."

---

*Əlavə: Sənin qarşına çıxa biləcək sualların cavabları `docs/presentation-questions.md`-də, demo ardıcıllığı isə `docs/demo-flow.md`-də yazılıb.*
