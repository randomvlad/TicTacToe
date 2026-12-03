package tictactoe.game;

import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import tictactoe.game.dao.model.Game;
import tictactoe.game.dao.model.Game.PlayerType;
import tictactoe.user.dao.AppUserRepository;
import tictactoe.user.dao.model.AppUser;

@Controller
@RequiredArgsConstructor
public class GameController {

    private final GameService gameService;

    private final AppUserRepository appUserRepository;

    @GetMapping("/")
    public String index(Principal principal, Model model) {
        AppUser appUser = getAppUser(principal);

        Game game = gameService.getLastGame(appUser);
        if (game == null) {
            game = gameService.create(appUser, true);
        }

        setModelGameAttributes(model, game);

        return "index";
    }

    /**
     * Start a new game. If computer goes first, then immediately select center tile for it.
     * <p>
     * Follows Post/Redirect/Get: state changes here, then the browser is redirected to {@link #index} for rendering.
     * Hence, a page refresh does not resubmit the form.
     */
    @PostMapping("/new-game")
    public String newGame(
            Principal principal,
            @RequestParam(value = "player-go-first", required = false, defaultValue = "false") boolean playerGoFirst
    ) {
        Game game = gameService.create(getAppUser(principal), playerGoFirst);

        if (!playerGoFirst) {
            // give computer a small advantage by always placing X in the center as its first move
            gameService.takeTurn(game, "1-1");
        }

        return "redirect:/";
    }

    /**
     * Mark a tile for the player and then immediately take a random turn for the computer.
     * <p>
     * Follows Post/Redirect/Get (see {@link #newGame}).
     */
    @PostMapping("/mark-tile")
    public String markTile(Principal principal, @RequestParam("tile-id") String tileId) {
        Game game = gameService.getLastGame(getAppUser(principal));

        gameService.takeTurn(game, tileId); // Player Turn
        gameService.takeTurnRandom(game); // Computer Turn

        return "redirect:/";
    }

    static void setModelGameAttributes(Model model, Game game) {
        boolean playerGoFirst = game.getPlayer1Type() == PlayerType.HUMAN;

        String playerStatus = switch (game.getState()) {
            case PLAYER_1_WIN -> playerGoFirst ? "WON" : "LOST";
            case PLAYER_2_WIN -> playerGoFirst ? "LOST" : "WON";
            case DRAW -> "DRAW";
            default -> "IN_PROGRESS";
        };

        model.addAttribute("playerGoFirst", playerGoFirst);
        model.addAttribute("playStatus", playerStatus);
        model.addAttribute("board", game.getRows());
    }

    private AppUser getAppUser(Principal principal) {
        AppUser appUser = appUserRepository.findByUsername(principal.getName());
        if (appUser == null) {
            throw new UsernameNotFoundException("Invalid username: " + principal.getName());
        }
        return appUser;
    }
}
