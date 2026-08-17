# BlogApp — Demo Ardıcıllığı (Brauzerdə nə göstərməli)

Bu sənəd, təqdimat zamanı brauzerdə addım-addım nə göstərməli olduğunu izah edir. Hər addımda: hara get, nə et, nəyi müəllimə göstər.

**Qeyd:** Demoya başlamazdan əvvəl tətbiqin işə salındığından əmin ol (`./mvnw spring-boot:run` və ya `java -jar target/Blog-0.0.1-SNAPSHOT.jar`) və PostgreSQL bazasının aktiv olduğunu yoxla. Tətbiq default olaraq `http://localhost:8080` ünvanında açılır.

Default admin hesabı (tətbiq ilk dəfə işə düşəndə avtomatik yaradılır):
- Email: `admin@blog.com`
- Şifrə: `Admin123!`

---

## Addım 1 — Ana səhifə (Public görünüş)

1. `http://localhost:8080/` ünvanına daxil ol.
2. Göstər: heç kim giriş etmədən belə bütün blog yazılarını görə bilir.
3. De: "Bura hər kəs üçün açıqdır, giriş tələb olunmur."

## Addım 2 — Bir yazıya baxmaq

1. Yazılardan birinin "Read More" linkinə klik et.
2. Göstər: tam yazı məzmunu açılır, altında şərhlər bölməsi var.
3. De: "Bu, `/post/{url}` ünvanıdır — URL yazının başlığından avtomatik yaradılıb."

## Addım 3 — Axtarış

1. Sağdakı "Blog Search" qutusuna bir söz yaz (məsələn yazılardan birinin başlığındakı sözü) və "Search" düyməsinə bas.
2. Göstər: uyğun gələn yazılar siyahılanır.
3. De: "Axtarış həm başlıqda, həm qısa təsvirdə axtarır, böyük-kiçik hərf fərqi qoymur."

## Addım 4 — Anonim şərh yazmaq

1. Hər hansı bir yazının altındakı "Leave a Comment" formasını doldur (ad, email, mətn) və "Submit" bas.
2. Göstər: şərh dərhal yazının altında görünür.
3. De: "Şərh yazmaq üçün giriş etmək lazım deyil — bu, bilərəkdən belə qurulub ki, hər kəs müzakirəyə qoşula bilsin."

## Addım 5 — Qeydiyyat

1. Naviqasiya panelindən "Register" linkinə klik et.
2. Yeni istifadəçi məlumatlarını doldur (ad, soyad, email, minimum 6 simvoldan ibarət şifrə) və "Register" bas.
3. Göstər: "You have registered successfully" mesajı çıxır.
4. De: "Yeni qeydiyyatdan keçən hər istifadəçi avtomatik olaraq GUEST rolu alır."

**Əlavə demo (istəyə görə):** Eyni email ilə yenidən qeydiyyatdan keçməyə cəhd et — "user already exists" xətasını göstər. Ya da şifrəni 3 simvol yaz — validasiya xətasını göstər.

## Addım 6 — Giriş (Login) — Guest kimi

1. "Login" linkinə klik et.
2. Az əvvəl yaratdığın hesabla giriş et.
3. Göstər: giriş uğurlu olanda avtomatik `/admin/posts` panelinə yönləndirilirsən.
4. De: "Bu, Guest-in öz idarəetmə panelidir — burada yalnız ÖZ yazılarımı görürəm."

## Addım 7 — Guest kimi post yaratmaq

1. "New Post" düyməsinə klik et.
2. Başlıq, qısa təsvir və məzmun yaz — məzmun sahəsinin zəngin mətn redaktoru (CKEditor) olduğunu göstər (qalın, siyahı və s. imkanları).
3. "Submit" bas.
4. Göstər: yeni post siyahıda görünür, URL avtomatik yaradılıb.

## Addım 8 — Guest kimi öz postunu redaktə/silmək

1. Yaratdığın postun yanındakı "Edit" düyməsinə klik et, bir şey dəyişib "Submit" bas.
2. Göstər: dəyişiklik saxlanıldı.
3. "Delete" düyməsinə klik et — təsdiq pəncərəsi çıxır ("Delete this post?").
4. Təsdiqlə, göstər ki, post silindi.

## Addım 9 — Təhlükəsizlik demo-su: IDOR qorunması (ən vacib hissə)

*Bu, sənin gördüyün işin ən güclü göstəricisidir — mütləq göstər.*

1. Guest hesabı ilə daxil olduğun halda, admin-in (və ya başqa istifadəçinin) yaratdığı bir postun ID-sini bil (məsələn admin girişindən əvvəl həmin postun redaktə linkinə baxıb ID-ni yadda saxla, məsələn `/admin/posts/1/edit`).
2. Guest sessiyasında birbaşa ünvan sətrinə bu URL-i yaz: `http://localhost:8080/admin/posts/1/edit` (burada `1` — sənə aid OLMAYAN bir post ID-si olmalıdır).
3. Göstər: sistem **403 (Forbidden)** səhifəsi göstərir — Guest başqasının postuna keçə bilmir.
4. De: "Bu, IDOR adlanan bir təhlükəsizlik boşluğunun qarşısının necə alındığını göstərir — mən bunu Service qatında sahiblik yoxlaması ilə həll etmişəm."

## Addım 10 — Çıxış və Admin kimi giriş

1. "Log Out" düyməsinə klik et.
2. "Login" səhifəsindən admin hesabı ilə daxil ol (`admin@blog.com` / `Admin123!`).
3. Göstər: admin panelində İNDİ BÜTÜN istifadəçilərin yazıları görünür (təkcə öz yazıları yox).
4. De: "Admin bütün sistemi idarə edə bilir — istənilən yazını və şərhi redaktə/silə bilər."

## Addım 11 — Şərhlərin idarə edilməsi

1. Naviqasiyadan "Comments" bölməsinə keç.
2. Göstər: bütün şərhlərin siyahısı, hər birinin yanında "Delete" düyməsi.
3. Bir şərhi sil, təsdiq pəncərəsini göstər.

## Addım 12 — Xəta səhifəsi demo-su

1. Ünvan sətrinə mövcud olmayan bir post URL-i yaz, məsələn: `http://localhost:8080/post/bu-yazi-yoxdur`.
2. Göstər: səliqəli, brendlənmiş 404 səhifəsi çıxır (adi "Whitelabel Error Page" əvəzinə).
3. De: "Mən xəta hallarını da idarə etmişəm ki, istifadəçi çirkin server xətası görməsin."

## Addım 13 — Responsive dizayn demo-su (istəyə görə, vaxt varsa)

1. Brauzer pəncərəsini kiçilt (və ya Developer Tools → Device Toolbar ilə mobil ölçüyə keç).
2. Göstər: naviqasiya paneli "hamburger" menyusuna çevrilir, sütunlar bir-birinin altına düzülür, cədvəllər öz daxilində sürüşür.
3. De: "Layihə Bootstrap-ın grid sistemi ilə mobil-uyğun hazırlanıb."

---

## Demo bitəndə deyiləcək yekun cümlə

"Gördüyünüz kimi, BlogApp — qeydiyyatdan tutmuş, rol-əsaslı icazələrə, post/şərh idarəetməsinə və təhlükəsizlik qorunmasına qədər tam işlək bir sistemdir."
