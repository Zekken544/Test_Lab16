# Лаборатори №16 — Эцсийн нэгтгэсэн даалгавар

**Оюутан:** М. Билгүүн-Эрдэнэ  
**Оюутны код:** B222270046  
**Хичээл:** F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест  
**Гүйцэтгэсэн хэлбэр:** Ганцаарчилсан

## Ашигласан орчин

```text
openjdk version "17.0.21.0.2" 2026-10-22 LTS
OpenJDK Runtime Environment Microsoft-15779939 (build 17.0.21.0.2+1-LTS)
OpenJDK 64-Bit Server VM Microsoft-15779939 (build 17.0.21.0.2+1-LTS, mixed mode, sharing)
Apache Maven 3.10.1 (3afd8084b5629f80b97750906a719879ed4cd283)
Maven home: C:\Users\satan\Downloads\apache-maven-3.10.1-bin\apache-maven-3.10.1
Java version: 17.0.21.0.2, vendor: Microsoft, runtime: C:\Program Files\Microsoft\jdk-17.0.21.21-hotspot
Default locale: en_US, platform encoding: Cp1252, time zone: Asia/Ulaanbaatar
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

## Лабораторийн зорилго

Кино театрын тасалбарын үнийн логик (`TicketPricing`) дээр курсын
гол урсгалыг нэг төсөл дээр гүйцэтгэсэн: спецификациас тест дизайн
(EP, BVA), JUnit тест, нуугдсан алдаа илрүүлж засах, хамралтын
хаалга, PIT-ээр mutation score хэмжих, мөн бүгдийг Git workflow
(хамгаалагдсан main, Pull Request, ногоон CI) дотор хийх.

## 1. Репозиторийн тохиргоо болон салбарын хамгаалалт

Эхлэлийн төслийг GitHub репозиторт байршуулж, `mvn -B clean verify`
болон PIT-ийг анх удаа ажиллуулсан.

| Шалгуур | Үр дүн |
|---|---|
| Эхлэлийн тестийн тоо | 8 (бүгд ногоон) |
| Checkstyle зөрчил | 0 |
| Мөрийн хамралт (LINE_MISSED) | 0 буюу 100% |
| Build | SUCCESS |
| PIT (эхлэл) | 31 мутант, 23 нь алагдсан (74%) |

Эхлэлийн код алдаатай байсан ч 8 тест ногоон, хамралт 100% байсан.

### Main салбарын хамгаалалт

Main салбарт Pull Request шаардах, `build` статус шалгалт шаардах,
force push хориглох дүрмийг GitHub Rulesets-ээр тохируулсан.
Шууд push хийхэд GitHub дараах байдлаар татгалзсан.

```text
remote: error: GH013: Repository rule violations found for refs/heads/main.
remote: - Changes must be made through a pull request.
remote: - Required status check "build" is expected.
 ! [remote rejected] main -> main (push declined due to repository rule violations)
```

- [Эхлэлийн шалгалт](results/mvn-verify-start.txt)
- [Эхлэлийн хамралт](results/jacoco-start.csv)
- [Эхлэлийн PIT](results/pit-start.txt)
- [Шууд push хийх туршилт](results/direct-push-rejected.txt)

## 2. Тест дизайн

Спецификаци нь `TicketPricing.java`-ийн Javadoc. Кодыг харахаас өмнө
EP ангиуд, BVA зааг утгууд, 27 мөртэй тестийн төлөвлөгөөг
[test-design.md](test-design.md)-д бөглөж, тестээс өмнө тусдаа commit
хийсэн ([9126c5c](https://github.com/Zekken544/Test_Lab16/commit/9126c5c)).

| Зааг | Тестлэсэн утгууд |
|---|---|
| 5 / 6 | 4, 5, 6, 7 |
| 17 / 18 | 16, 17, 18, 19 |
| 64 / 65 | 63, 64, 65, 66 |
| 120 / 121 | 119, 120, 121, 122 |
| Бүлэг 9 / 10 | 8, 9, 10, 11 |
| Амралтын өдөр | true, false |

## 3. Pull Request №1 — тестүүд алдааг илрүүлсэн

[Pull Request №1](https://github.com/Zekken544/Test_Lab16/pull/1)

`feature/spec-tests` салбарт `@ParameterizedTest` ба `@CsvSource`
ашиглан зааг утгын тестүүдийг нэмсэн. Эхний 8 тестийг хэвээр хадгалсан.
Нийт 33 тест болж, засвараас өмнө 4 нь улаан гарсан.

```text
[ERROR]   TicketPricingTest.basePriceAtBoundaries:93 expected: <4000> but was: <10000>
[ERROR]   TicketPricingTest.basePriceAtBoundaries:93 expected: <5000> but was: <0>
[ERROR]   TicketPricingTest.finalPriceAtBoundaries:109 expected: <12000> but was: <10500>
[ERROR]   TicketPricingTest.finalPriceAtBoundaries:109 expected: <10200> but was: <8925>
```

Улаан тест нь 4 боловч алдаа нь кодын 3 өөр байрлал байсан.

### Олдсон алдаанууд

| № | Код | Спецификаци | Баригч тест | Төрөл |
|---|---|---|---|---|
| 1 | `basePrice`: `if (age <= 6)` | 0-5 нас үнэгүй, 6 нас 5000 | `basePriceAtBoundaries`: expected 5000 but was 0 | Зааг (off-by-one) |
| 2 | `basePrice`: `if (age > 65)` | 65-120 нас 4000 | `basePriceAtBoundaries`: expected 4000 but was 10000 | Зааг (`>` ба `>=`) |
| 3 | `finalPrice`: `price + price / 20` | Амралтын өдөр 20% нэмэгдэл | `finalPriceAtBoundaries`: expected 12000 but was 10500, expected 10200 but was 8925 | Тогтмол (5% ба 20%) |

Гурав дахь алдаа нэг мөрөнд байгаа боловч амралтын өдөр ба бүлгийн
хөнгөлөлт хосолсон тестийг (10200) мөн унагасан. Иймээс унасан тестийн
тоо алдааны тоотой тэнцэхгүй.

### Засвар

Засвар нь зөвхөн `src/main` дотор хийгдсэн
([76dabf6](https://github.com/Zekken544/Test_Lab16/commit/76dabf6)).
Дараа нь бүх 33 тест ногоон болж, Checkstyle болон хамралтын хаалт
давсан.

| Commit | Үр дүн |
|---|---|
| [0236f4d](https://github.com/Zekken544/Test_Lab16/commit/0236f4d) | 33 тестээс 4 нь улаан |
| [76dabf6](https://github.com/Zekken544/Test_Lab16/commit/76dabf6) | Алдаа 1-3-ыг зассан |
| [6b7cef8](https://github.com/Zekken544/Test_Lab16/commit/6b7cef8) | 33/33 ногоон, BUILD SUCCESS |

- [Улаан тестийн үр дүн](results/mvn-test-red.txt)
- [Засварын дараах үр дүн](results/mvn-verify-fixed.txt)

### Өөрийн кодын хяналт

`review-checklist.md`-ийн дагуу өөрийн PR-ыг шалгаж, кодын мөрөнд
хоёр сэтгэгдэл бичсэн.

| Олдвор | Checklist-ийн чиглэл | Тайлбар |
|---|---|---|
| `if (age >= 65)` | Зөв байдал | Хуучин `age > 65` нөхцөл 65 настай хүнд 10000 төгрөг тооцдог байсан. `>=` болгосноор 4000 болсон. |
| `"30, true, 1, 12000"` мөр | Тестүүд | Эхний тест зөвхөн үнэ нэмэгдсэн эсэхийг шалгаж байсан тул 10500 ч тэнцдэг байв. Яг 12000 гэж шалгаснаар алдаа илэрсэн. |

## 4. Pull Request №2 — mutation score

[Pull Request №2](https://github.com/Zekken544/Test_Lab16/pull/2)

Засвартай код дээр PIT-ийг ажиллуулсан.

| Үе | Мутантын тоо | Алагдсан | Score |
|---|---:|---:|---:|
| Эхлэл (алдаатай код, 8 тест) | 31 | 23 | 74% |
| PR №2-оос өмнө ([pit-before](results/pit-before.txt)) | 32 | 32 | 100% |
| PR №2-оос хойш ([pit-after](results/pit-after.txt)) | 32 | 32 | 100% |

PR №1-ийн зааг утгын тестүүд харьцуулалтын бүх мутантыг (`<` ба `<=`,
`>` ба `>=`) алсан тул амьд мутант үлдээгүй. Иймээс "дор хаяж 2 амьд
мутантыг алах" нөхцөлийг биш, "бүгд үхсэн бол тайлбарла" нөхцөлийг
хэрэгжүүлсэн. Нэмэлтээр `TicketPricingCombinedTest` класс нэмсэн:
амралтын өдөр ба бүлгийн хөнгөлөлт хосолсон 12 параметртэй тест,
мөн `finalPrice`-ийн хүчингүй нас болон сөрөг бүлгийн 2 exception тест.
Үндсэн код өөрчлөгдөөгүй тул мутантын тоо 32 хэвээр үлдсэн.

## 5. Дүгнэлт

Эхлэлийн 8 тест ангиудын дундаас авсан аюулгүй утгуудыг шалгадаг тул гурван алдааны аль нэгийг ч илрүүлээгүй бөгөөд мөрийн хамралт 100% байсан.
PIT эхлэлийн кодод 31 мутантын 23-ыг (74%) алсан нь өндөр хамралт сайн тест гэсэн үг биш гэдгийг харуулсан.
Кодоос өмнө EP ба BVA хүснэгтийг спецификациас бөглөж commit хийсний дараа 33 тест болж, 4 тест улаан гарсан.
Эдгээр 4 тест нь `age <= 6`, `age > 65`, `price / 20` гэсэн гурван өөр алдаанаас үүссэн.
Зааг утгын тестүүд 5/6 болон 64/65 дээрх off-by-one алдааг барьсан.
Амралтын өдрийн нэмэгдлийг яг 12000 гэж шалгасан тест нь эхлэлийн `>` гэсэн сул тестийн алдсан 5%-ийн тогтмолын алдааг илрүүлсэн.
Алдаа засагдсаны дараа 33 тест ногоон болж, PIT 32 мутантыг бүгдийг нь алсан.
Мөрийн хамралт код ажилласныг л хэмждэг бол mutation score тестүүд кодын өөрчлөлтийг барьж чадаж буйг хэмждэг учраас хоёр үзүүлэлт өөр зүйлийг хэлнэ.
Хамгаалагдсан main салбар шууд push хийхийг хориглож, бүх өөрчлөлтийг Pull Request болон ногоон CI-аар оруулсан.
Бодит ажилд спецификациас тест дизайныг эхэлж хийж, зааг утга бүрийг шалгаад, дараа нь PIT-ээр тестийн чанарыг хэмжих урсгалыг ашиглана.