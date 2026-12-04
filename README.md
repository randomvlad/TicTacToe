<h1 align="center">
    <img alt="Tic-tac-toe App Logo" src="/src/main/resources/static/images/tic-tac-toe.png"><br>Tic-tac-toe App
</h1>

[![CI Build](https://github.com/randomvlad/TicTacToe/actions/workflows/gradle.yml/badge.svg)](https://github.com/randomvlad/TicTacToe/actions/workflows/gradle.yml) [![CodeQL](https://github.com/randomvlad/TicTacToe/actions/workflows/codeql.yml/badge.svg)](https://github.com/randomvlad/TicTacToe/actions/workflows/codeql.yml) [![Codacy Badge](https://api.codacy.com/project/badge/Grade/29cefa86b61a40a48649f34d88e9a069)](https://app.codacy.com/gh/randomvlad/TicTacToe?utm_source=github.com&utm_medium=referral&utm_content=randomvlad/TicTacToe&utm_campaign=Badge_Grade) [![codecov](https://codecov.io/github/randomvlad/tictactoe/graph/badge.svg?token=3IASBGMWTF)](https://codecov.io/github/randomvlad/tictactoe) [![Snyk Security Monitoring](https://img.shields.io/badge/Snyk-monitored-8A2BE2?logo=snyk)](https://snyk.io/test/github/randomvlad/TicTacToe) [![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/randomvlad/TicTacToe/badge)](https://scorecard.dev/viewer/?uri=github.com/randomvlad/TicTacToe)
[![MIT license](https://img.shields.io/badge/license-MIT-blue.svg)](https://github.com/randomvlad/TicTacToe/blob/master/LICENSE.txt)

A password-protected web app to play tic-tac-toe against a simple computer opponent.

> [!Note]
> Back in 2015, I was given a take-home interview test to create a tic-tac-toe game. Over the years I kept tinkering and expanding the project to a more "production grade" level. It includes 90%+ test coverage, security scans, user login, a persistence layer, [auto-generated docs](https://randomvlad.github.io/TicTacToe/), and clean, DRY code written with best practices and low coupling in mind. The interview loop has long been closed, but the project took on a life of its own as a [happy accident](https://www.youtube.com/shorts/KKN-qE2bRuU).

## Overview
* Play on a 3x3 board, choosing whether to go first or second.
* The computer opponent picks squares at random, except when it moves first, in which case it always takes the center square.
* User game data is persisted to an in-memory database. As long as the server is not restarted, a player can leave and return to finish an in-progress game.
* App is secured with a username and password login. The database is seeded with users `rick` and `morty` with password `pickle`.
* UI is rendered server-side for simplicity, so each move triggers a full page refresh.
* To learn more about the project and lessons learned, see [Little Code Gems](docs/code-gems.md).
* Unit tests are in [src/test/java/tictactoe/*](src/test/java/tictactoe).

## Tech Stack
| | Technology |
|---|---|
| __Language__ | Java 27 |
| __Framework__ | Spring Boot 4 |
| __Data Layer__ | H2 Database, JPA & Hibernate |
| __UI Layer__ | [Thymeleaf](https://www.thymeleaf.org/), [Bootstrap](https://getbootstrap.com/), HTML, CSS, JavaScript |
| __Testing__ | JUnit, Mockito, AssertJ |
| __Build Tools & CI__ | Gradle, GitHub Actions |

## Install & Run
* Clone repo `git clone https://github.com/randomvlad/TicTacToe.git` and navigate `cd TicTacToe`
* Pick one of the following installation options:
  * **Option 1**: Install Java 27. Tip: use [SDKMAN!](https://sdkman.io/install/) to easily manage different Java versions.
    * Run applicable [Gradle Wrapper](https://docs.gradle.org/current/userguide/gradle_wrapper.html#sec:using_wrapper) command:
      * macOS/Linux: `./gradlew bootRun`
      * Windows: `gradlew.bat bootRun`
  * **Option 2**: Install Docker, e.g. [Docker Desktop](https://docs.docker.com/get-docker/). Tip: on macOS, a lightweight free alternative is [Colima](https://github.com/abiosoft/colima).
    * Build the image: `docker build -t tictactoe .`
    * Run the container: `docker run --rm -p 8080:8080 tictactoe`
* Once app is running, go to [http://localhost:8080/tictactoe/](http://localhost:8080/tictactoe/).
* Log in with username `rick` or `morty` and password `pickle` to play a game.
* To stop the app, press `Ctrl+C` in the terminal.

## HTTP Endpoints

Check the [HTTP endpoint docs](https://randomvlad.github.io/TicTacToe/).

> [!Note]
> The app renders HTML server-side, so its endpoints are browser routes (page loads and form posts) and not a JSON API. Docs are generated with [Spring REST Docs](https://spring.io/projects/spring-restdocs). To build the docs locally, run `./gradlew asciidoctor` and open `build/docs/asciidoc/index.html`.

## Data Schema

The app’s data is stored in two relational tables, `APP_USER` and `GAME`.

<img src="docs/images/tictactoe-db-schema-diagram.png" style="height: 250px" alt="Tic-tac-toe DB Schema Diagram" />

Table definitions:
```sql
create table PUBLIC.APP_USER
(
  ID       BIGINT not null primary key,
  PASSWORD CHARACTER VARYING(255),
  USERNAME CHARACTER VARYING(255)
);

create table PUBLIC.GAME
(
  NEXT_MOVE    TINYINT,
  PLAYER1_TYPE TINYINT,
  PLAYER2_TYPE TINYINT,
  STATE        TINYINT,
  APP_USER_ID  BIGINT,
  ID           BIGINT not null primary key,
  ROWS         JSON,
  constraint FKT1UCX1TG677JTR30CQDLR16O5 foreign key (APP_USER_ID) references PUBLIC.APP_USER,
  check ("NEXT_MOVE" BETWEEN 0 AND 1),
  check ("PLAYER1_TYPE" BETWEEN 0 AND 1),
  check ("PLAYER2_TYPE" BETWEEN 0 AND 1),
  check ("STATE" BETWEEN 0 AND 3)
);
```

Tic-tac-toe game state is persisted as JSON (an array of string arrays) to the `GAME.ROWS` column. Example:
```json
[
  ["","o","x"],
  ["o","x",""],
  ["x","",""]
]
```

## Screenshots

### Login Page
<img src="docs/images/tictactoe-screenshot-login.png" style="height: 600px" alt="Tic-tac-toe app login screenshot" />

### Game Won
<img src="docs/images/tictactoe-screenshot-win.png" style="height: 600px;" alt="Tic-tac-toe app won game screenshot" />

### Game Lost
<img src="docs/images/tictactoe-screenshot-loss.png" style="height: 600px;" alt="Tic-tac-toe app lost game screenshot" />

### Game Drawn
<img src="docs/images/tictactoe-screenshot-draw.png" style="height: 600px;" alt="Tic-tac-toe app draw game screenshot" />

### Custom Error Page 
<img src="docs/images/tictactoe-screenshot-error-page.png" style="height: 600px;" alt="Tic-tac-toe app error page screenshot" />
