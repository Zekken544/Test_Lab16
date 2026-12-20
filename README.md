# Лаб 16 — Эцсийн нэгтгэсэн даалгавар (TicketPricing)

Оюутан: Bilguun-Erdene Munkhbat | Код: B222270046

## Хувилбарууд

    openjdk version "17.0.21.0.2" 2026-10-22 LTS
    OpenJDK Runtime Environment Microsoft-15779939 (build 17.0.21.0.2+1-LTS)
    OpenJDK 64-Bit Server VM Microsoft-15779939 (build 17.0.21.0.2+1-LTS, mixed mode, sharing)
    Apache Maven 3.10.1 (3afd8084b5629f80b97750906a719879ed4cd283)
    Maven home: C:\Users\satan\Downloads\apache-maven-3.10.1-bin\apache-maven-3.10.1
    Java version: 17.0.21.0.2, vendor: Microsoft, runtime: C:\Program Files\Microsoft\jdk-17.0.21.21-hotspot
    Default locale: en_US, platform encoding: Cp1252, time zone: Asia/Ulaanbaatar
    OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"

## Тест дизайн

[test-design.md](test-design.md) — тестээс өмнө commit хийсэн (git log-оор харагдана).

## Олдсон алдаанууд

| № | Мөр / код | Спецификаци | Баригч тест | Төрөл |
|---|-----------|-------------|-------------|-------|
| 1 | basePrice: `if (age <= 6)` | 0-5 нас үнэгүй, 6 нас 5000 | basePrice(6) | зааг (off-by-one) |
| 2 | basePrice: `if (age > 65)` | 65-120 нас 4000 | basePrice(65) | зааг (`>` vs `>=`) |
| 3 | finalPrice: `price + price / 20` | амралтын өдөр 20% нэмэгдэл | finalPrice(30, true, 1) | тогтмол (5% vs 20%) |

results/mvn-test-red.txt-ийн холбогдох мөрүүд:

Алдаа 1:

    org.opentest4j.AssertionFailedError: expected: <5000> but was: <0>
    [ERROR]   TicketPricingTest.basePriceAtBoundaries:93 expected: <5000> but was: <0>

Алдаа 2:

    org.opentest4j.AssertionFailedError: expected: <4000> but was: <10000>
    [ERROR]   TicketPricingTest.basePriceAtBoundaries:93 expected: <4000> but was: <10000>

Алдаа 3:

    org.opentest4j.AssertionFailedError: expected: <12000> but was: <10500>
    [ERROR]   TicketPricingTest.finalPriceAtBoundaries:109 expected: <12000> but was: <10500>

## PIT (mutation testing)

| Үе | Generated | Killed | Score |
|----|-----------|--------|-------|
| Өмнө (results/pit-before.txt) | 32 | 32 | 100% |
| Дараа (results/pit-after.txt) | 32 | 32 | 100% |

PIT-ийн эхний ажиллуулалтаар амьд мутант байгаагүй. Учир нь PR #1-ийн зааг утгын тестүүд харьцуулалтын операторын мутантуудыг (`<` vs `<=`, `>` vs `>=`) бүгдийг нь алсан. PR #2-д амралтын өдөр ба бүлгийн хөнгөлөлтийг хослуулсан параметрт тестүүд нэмж, тооцооны мутантуудыг шалгах хүрээгээ өргөтгөсөн.

## Дүгнэлт

Starter-ийн 8 тест ангиудын дундаас авсан аюулгүй утгууд дээр суурилсан тул гурван алдааны аль ч нэгийг илрүүлээгүй, хамралт 100% байсан ч код алдаатай байв. EP ба BVA-г спецификациас кодоос өмнө хийснээр 5/6, 64/65 заагийн тестүүд бичигдэж, `age <= 6` ба `age > 65` гэсэн off-by-one алдааг барьсан. Амралтын өдрийн 20% нэмэгдлийг яг хэмжээгээр нь шалгасан тест (12000) нь 5% гэсэн тогтмолын алдааг илрүүлсэн бол starter-ийн `>` гэсэн сул тест үүнийг барьж чадаагүй. Алдаа бүрийг тусдаа commit-оор зассан тул улаан CI-аас ногоон CI руу шилжсэн түүх PR #1-ийн Checks дээр үлдсэн. Мөрийн хамралт нь тестийн үед код ажилласан эсэхийг л хэмждэг бол mutation score нь тестүүд кодын өөрчлөлтийг барьж чадаж буйг хэмждэг тул хоёр үзүүлэлт өөр зүйлийг хэлнэ. PIT-ийн оноо 100%-иас 100% боллоо. Self-review үеэр `>=` ба тестийн хүлээгдэх утгын асуудлыг inline сэтгэгдлээр тэмдэглэсэн. Branch protection нь main руу шууд push хийхийг хориглож, бүх өөрчлөлтийг PR болон ногоон CI-аар оруулахыг баталгаажуулсан. Бодит ажилд спецификациас тест дизайныг эхэлж хийж, зааг утга бүрийг шалгаад, дараа нь PIT-ээр тестийн чанарыг хэмжих урсгалыг ашиглана. Энэ урсгалын гол сургамж нь алдаа зааг дээр амьдардаг тул ногоон тест ба өндөр хамралт хоёрт итгэхээсээ өмнө тестийн чанарыг хэмжих ёстой явдал юм.