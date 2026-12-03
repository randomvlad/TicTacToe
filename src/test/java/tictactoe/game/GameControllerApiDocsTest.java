package tictactoe.game;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.when;
import static org.springframework.restdocs.headers.HeaderDocumentation.headerWithName;
import static org.springframework.restdocs.headers.HeaderDocumentation.responseHeaders;
import static org.springframework.restdocs.mockmvc.MockMvcRestDocumentation.document;
import static org.springframework.restdocs.request.RequestDocumentation.formParameters;
import static org.springframework.restdocs.request.RequestDocumentation.parameterWithName;

import jakarta.servlet.http.Cookie;
import java.security.Principal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restdocs.test.autoconfigure.AutoConfigureRestDocs;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.restdocs.request.ParameterDescriptor;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import tictactoe.game.dao.model.Game;
import tictactoe.user.dao.AppUserRepository;
import tictactoe.user.dao.model.AppUser;

/**
 * Generates the Spring REST Docs snippets for the game endpoints (see {@code src/docs/asciidoc/index.adoc}).
 * <p>
 * Requests use the real context path and a session cookie, so the generated {@code curl} and HTTP examples match what
 * a logged-in browser sends to a locally running app. Game behavior itself is covered by {@link GameControllerTest}.
 */
@WebMvcTest(GameController.class)
@AutoConfigureRestDocs(uriHost = "localhost", uriPort = 8080)
class GameControllerApiDocsTest {

    static final String CONTEXT_PATH = "/tictactoe";

    static final Cookie SESSION_COOKIE = new Cookie("JSESSIONID", "B6C1E2F0A9D84C7E5F3A2B1C0D9E8F7A");

    /**
     * Security filters are not part of this test slice, so the token is only here to appear in the docs. The running
     * app rejects a {@code POST} without one.
     */
    static final String CSRF_TOKEN = "q4XkCZs1J7mWb0tR9yHnLgE2vPaF8uDi";

    @Autowired
    MockMvcTester mockMvcTester;

    @MockitoBean
    GameService mockGameService;

    @MockitoBean
    AppUserRepository mockUserRepository;

    @MockitoBean
    Principal mockPrincipal;

    AppUser appUser;

    @BeforeEach
    void setUp() {
        when(mockPrincipal.getName()).thenReturn("rick");

        appUser = new AppUser();
        when(mockUserRepository.findByUsername(any())).thenReturn(appUser);
    }

    @Test
    void index_LastGame_Documented() {
        // given
        Game lastGame = GameService.newGameInstance(appUser, true);
        when(mockGameService.getLastGame(any())).thenReturn(lastGame);

        // when
        assertThat(mockMvcTester.get()
                .uri(CONTEXT_PATH + "/")
                .contextPath(CONTEXT_PATH)
                .principal(mockPrincipal)
                .cookie(SESSION_COOKIE)
        ) // then
                .hasStatusOk()
                .hasViewName("index")
                .apply(document("index"));
    }

    @Test
    void newGame_PlayerGoFirst_Documented() {
        // given
        Game game = GameService.newGameInstance(appUser, true);
        when(mockGameService.create(any(), anyBoolean())).thenReturn(game);

        // when
        assertThat(mockMvcTester.post()
                .uri(CONTEXT_PATH + "/new-game")
                .contextPath(CONTEXT_PATH)
                .principal(mockPrincipal)
                .cookie(SESSION_COOKIE)
                .param("player-go-first", "true")
                .param("_csrf", CSRF_TOKEN)
        ) // then
                .hasStatus3xxRedirection()
                .hasRedirectedUrl(CONTEXT_PATH + "/")
                .apply(document("new-game",
                        formParameters(
                                csrfParameter(),
                                parameterWithName("player-go-first")
                                        .optional()
                                        .description("`true` if the player moves first and plays X. "
                                                + "Defaults to `false`: the computer moves first and takes the "
                                                + "center tile.")),
                        responseHeaders(
                                headerWithName("Location").description("The game page, which renders the new game."))
                ));
    }

    @Test
    void markTile_InProgressGame_Documented() {
        // given
        Game lastGame = GameService.newGameInstance(appUser, true);
        when(mockGameService.getLastGame(any())).thenReturn(lastGame);

        // when
        assertThat(mockMvcTester.post()
                .uri(CONTEXT_PATH + "/mark-tile")
                .contextPath(CONTEXT_PATH)
                .principal(mockPrincipal)
                .cookie(SESSION_COOKIE)
                .param("tile-id", "1-1")
                .param("_csrf", CSRF_TOKEN)
        ) // then
                .hasStatus3xxRedirection()
                .hasRedirectedUrl(CONTEXT_PATH + "/")
                .apply(document("mark-tile",
                        formParameters(
                                csrfParameter(),
                                parameterWithName("tile-id")
                                        .description("Tile to mark, as `{row}-{col}` with 0-based indexes, "
                                                + "e.g. `0-0` is top left and `1-1` is the center.")),
                        responseHeaders(
                                headerWithName("Location").description("The game page, which renders the updated "
                                        + "board."))
                ));
    }

    static ParameterDescriptor csrfParameter() {
        return parameterWithName("_csrf").description("CSRF token. Thymeleaf adds it to the app's forms as a hidden "
                + "field, so copy it from the game page.");
    }
}
