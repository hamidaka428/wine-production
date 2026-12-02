#!/usr/bin/env bash

set -euo pipefail

: "${STUDENT_A:?Задайте STUDENT_A=<GitHub потребител на Студент А>}"
: "${STUDENT_B:?Задайте STUDENT_B=<GitHub потребител на Студент Б>}"

REPO=$(gh repo view --json nameWithOwner -q .nameWithOwner)
echo "Репо: $REPO"

gh label create student-a --color 1f6feb --description "Студент А: склад, справки, известия" --force
gh label create student-b --color e8590c --description "Студент Б: потребители, производство, бутилиране" --force
gh label create shared    --color 8b949e --description "Заедно" --force
gh label create docs      --color 0e8a16 --description "Документация" --force
gh label create bonus     --color d4a72c --description "Бонус точка" --force

milestone() {
  gh api "repos/$REPO/milestones" -f title="$1" -f due_on="$2T21:00:00Z" >/dev/null 2>&1 \
    && echo "milestone: $1" || echo "milestone вече съществува: $1"
}
milestone "Седмица 1" 2026-12-06
milestone "Седмица 2" 2026-12-13
milestone "Седмица 3" 2026-12-20
milestone "Седмица 4" 2026-12-27
milestone "Седмица 5" 2027-01-03
milestone "Седмица 6" 2027-01-10
milestone "Седмица 7" 2027-01-17
milestone "Седмица 8" 2027-01-24
milestone "Седмица 9" 2027-01-31

issue() {
  gh issue create --title "$1" --milestone "$2" --label "$3" --assignee "$4" --body "$5" >/dev/null
  echo "issue: $1"
}
A=$STUDENT_A
B=$STUDENT_B
AB="$STUDENT_A,$STUDENT_B"

issue "Анализ: роли, права, функционални изисквания" "Седмица 1" "shared,docs" "$AB" \
"Прегледайте и одобрете раздели 1–3 от документа с анализа.
- [ ] Ролите и матрицата с права
- [ ] ФИ-01…ФИ-23 и НФИ
- [ ] Отговор от преподавателя за отворените въпроси (раздел 7)"
issue "ER модел (Чен) и релационна схема" "Седмица 1" "student-a,docs" "$A" \
"- [ ] ER диаграма в draw.io (docs/er-chen.drawio) с атрибутите на същностите
- [ ] Описание на таблиците в документацията
- [ ] db/V1__init.sql пуснат локално без грешки"
issue "Use Case диаграма" "Седмица 1" "student-b,docs" "$B" \
"- [ ] Use Case в draw.io или StarUML (docs/use-case.drawio)
- [ ] Кратко описание на всеки случай на употреба"
issue "Стартово репо, CI и локална база" "Седмица 1" "shared" "$AB" \
"- [ ] Двамата клонират репото и пускат mvn javafx:run
- [ ] db.properties е настроен локално (не е в git)
- [ ] GitHub Actions минава зелено
- [ ] Защита на клона main: само през PR с 1 одобрение"

issue "GenericDao и интеграционен тест с H2" "Седмица 2" "student-a" "$A" \
"- [ ] GenericDao<T>: findById, findAll, save, update, delete
- [ ] Помощен метод за транзакция (inTransaction)
- [ ] src/test/resources с H2 за интеграционни тестове
- [ ] Логване на грешки с Log4j 2"
issue "ФИ-01 Вход с BCrypt" "Седмица 2" "student-b" "$B" \
"- [ ] Ентитет AppUser, UserDao
- [ ] AuthService.login() с BCrypt проверка; неактивен потребител не влиза
- [ ] login.fxml и контролер
- [ ] CurrentUser (кой е влязъл)
- [ ] JUnit тестове: вярна/грешна парола, неактивен"
issue "Главен прозорец, меню по роли, AppContext (DI)" "Седмица 2" "student-b" "$B" \
"- [ ] AppContext създава DAO и service обекти
- [ ] FXMLLoader.setControllerFactory подава зависимостите
- [ ] Меню, което показва само позволените за ролята екрани"
issue "Документация: технологии, архитектура, модули" "Седмица 2" "student-b,docs" "$B" \
"- [ ] Проучване и избор на технологии
- [ ] Архитектурен модел и структура на проекта
- [ ] Дефиниция на модулите"

issue "ФИ-05, ФИ-06 Сортове грозде" "Седмица 3" "student-a" "$A" \
"- [ ] Ентитет GrapeVariety (WHITE/RED, добив л/kg, минимум)
- [ ] DAO, service с валидации, екран
- [ ] JUnit тестове на валидациите"
issue "ФИ-07 Приход на грозде" "Седмица 3" "student-a" "$A" \
"- [ ] Ентитет GrapeMovement, GrapeStockService.receive() и consume()
- [ ] Наличност = сума на движенията; не може да стане отрицателна
- [ ] Екран за приход; JUnit тестове"
issue "ФИ-02…ФИ-04 Създаване на оператори и домакини" "Седмица 3" "student-b" "$B" \
"- [ ] Екран за потребители (само за ADMIN)
- [ ] Създаване, деактивиране; уникално потребителско име
- [ ] JUnit тестове"

issue "ФИ-08, ФИ-09 Видове бутилки и приход" "Седмица 4" "student-a" "$A" \
"- [ ] Ентитети BottleType, BottleMovement
- [ ] BottleStockService.receive() и consume(); екрани; тестове"
issue "ФИ-10 Критични минимуми" "Седмица 4" "student-a" "$A" \
"- [ ] Екран за задаване на минимуми (ADMIN) за сортове и бутилки"
issue "ФИ-11, ФИ-12 Вина и рецепти" "Седмица 4" "student-b" "$B" \
"- [ ] Ентитети WineType, RecipeItem
- [ ] Валидация: поне един сорт, сума на дяловете = 100%
- [ ] Екран; JUnit тестове"

issue "ФИ-20…ФИ-22 Известия" "Седмица 5" "student-a" "$A" \
"- [ ] StockListener (Observer) — извиква се след всяко движение
- [ ] Проверка при старт и по график (ScheduledExecutorService)
- [ ] Без повторение на невидяно известие
- [ ] Панел с известия; тестове"
issue "ФИ-13, ФИ-14 Производство на партида" "Седмица 5" "student-b" "$B" \
"- [ ] Изчисление kg = литри × дял ÷ добив
- [ ] Отказ при недостатъчно грозде; иначе изписване в една транзакция
- [ ] Екран; JUnit тестове с Mockito"
issue "Class диаграма" "Седмица 5" "student-b,docs" "$B" \
"- [ ] docs/class-diagram.drawio — модел, DAO, service"

issue "ФИ-17…ФИ-19 Справки за период" "Седмица 7" "student-a" "$A" \
"- [ ] ReportDao със заявките от db/reports.sql
- [ ] Екран: избор на период и вид справка, таблица
- [ ] Интеграционни тестове с известни данни"
issue "ФИ-15 Бутилиране" "Седмица 6" "student-b" "$B" \
"- [ ] Ентитети Bottling, BottlingItem
- [ ] Проверка: не повече от остатъка вино и наличните бутилки
- [ ] Изписване на бутилки в една транзакция; екран; тестове"
issue "ФИ-16 Бонус: оптимално разпределение по бутилки" "Седмица 7" "student-b,bonus" "$B" \
"- [ ] Strategy: най-голямата бутилка първа (прост вариант)
- [ ] Strategy: оптимално — минимален остатък, после минимален брой бутилки (DP)
- [ ] JUnit тестове с гранични случаи"
issue "Sequence диаграми — модули на А" "Седмица 7" "student-a,docs" "$A" \
"- [ ] Приход и известие
- [ ] Справка за период"
issue "Sequence диаграми — модули на Б" "Седмица 7" "student-b,docs" "$B" \
"- [ ] Вход
- [ ] Производство
- [ ] Бутилиране"

issue "Интеграционни и функционални тестове" "Седмица 8" "shared" "$AB" \
"- [ ] Целият път: приход → производство → бутилиране → справка
- [ ] Функционални тестове по ФИ-01…ФИ-23 (таблица с резултати)"
issue "Финален документ" "Седмица 8" "shared,docs" "$AB" \
"- [ ] Сглобяване на всички раздели по изискванията
- [ ] Тестови резултати
- [ ] Заглавна страница с имена и факултетни номера"
issue "Release v1.0 и предаване (срок 01.02.2027)" "Седмица 9" "shared" "$AB" \
"- [ ] tag v1.0 и Release в GitHub с .jar и SQL скриптовете
- [ ] Документацията е предадена
- [ ] Всеки може да обясни модулите на другия"

echo "Готово."