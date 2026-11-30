# Производство на вина — Вариант 08

Курсов проект (JavaFX + PostgreSQL), ТУ–Варна. Екип от двама: **Студент А** (склад, справки, известия) и **Студент Б** (потребители, производство, бутилиране).

Срок за предаване: **01.02.2027** · Защита: **01–12.02.2027**

## Технологии

Java 21 · JavaFX 21 · Maven · PostgreSQL · JPA (Hibernate 6) · Log4j 2 · JUnit 5 + Mockito · BCrypt

## Първо стартиране

1. Инсталирайте **JDK 21**, **PostgreSQL** (14 или по-нов) и IntelliJ IDEA.
2. Създайте базата и пуснете схемата:
   ```
   createdb -U postgres wine
   psql -U postgres -d wine -f db/V1__init.sql
   ```
   Ако има и `V2__...sql`, `V3__...sql` — пуснете ги по ред.
3. Копирайте `db.properties.example` като `db.properties` и попълнете паролата си за PostgreSQL. Този файл не се качва в git.
4. Стартирайте:
   ```
   mvn javafx:run
   ```
   или от IntelliJ — клас `bg.tuvarna.wine.app.Launcher`.

Първи потребител: `admin` / `admin` — сменете паролата след първия вход.

## Структура

```
src/main/java/bg/tuvarna/wine/
  app/            Launcher, MainApp, AppContext (DI)
  model/          JPA ентитети
  dao/            JpaUtil, GenericDao, DAO класове
  service/        бизнес логика и транзакции
  notification/   проверка за минимум, известия
  ui/controller/  JavaFX контролери
src/main/resources/
  fxml/  css/  log4j2.xml  META-INF/persistence.xml
db/               V1__init.sql (схема), reports.sql (справки)
docs/             диаграми и документация
scripts/          create-issues.sh (задачите в GitHub)
```

## Правила за работа

- `main` винаги се компилира и стартира. Работи се в клонове `feature/<кратко-име>`, в `main` влиза само през Pull Request с преглед от другия.
- Merge с **Create a merge commit** (не Squash) — пази седмичната история на commits.
- Commit съобщения: `тип(модул): какво е направено`, напр. `feat(grapes): екран за приход на грозде`. Типове: `feat`, `fix`, `test`, `docs`, `refactor`, `chore`.
- Поне 2–3 commits на човек всяка седмица.
- Схемата на базата се променя **само с нов файл** `db/V<N>__<описание>.sql`. Стари файлове не се редактират.
- `hibernate.hbm2ddl.auto` остава `validate` — Hibernate не пипа схемата.
- Пароли и `db.properties` не влизат в git.
