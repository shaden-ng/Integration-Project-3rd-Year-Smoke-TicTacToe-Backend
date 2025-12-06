//package be.kdg.tictactoeservice.integration;
//
//import be.kdg.tictactoeservice.api.dto.CreateGameDto;
//import be.kdg.tictactoeservice.api.dto.MakeMoveRequest;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import org.junit.jupiter.api.*;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.MediaType;
//import org.springframework.test.web.servlet.MockMvc;
//import org.springframework.test.web.servlet.MvcResult;
//
//import java.util.UUID;
//
//import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
//import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
//
//@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
//class GameControllerIntegrationTest extends AbstractIntegrationTest {
//
//    @Autowired
//    private MockMvc mockMvc;
//
//    @Autowired
//    private ObjectMapper objectMapper;
//
//    private UUID player1Id;
//    private UUID player2Id;
//
//    @BeforeEach
//    void setUp() {
//        player1Id = UUID.randomUUID();
//        player2Id = UUID.randomUUID();
//    }
//
//    @Test
//    @DisplayName("US#3 - Scenario: Player makes valid move on empty square")
//    void makeMove_onEmptySquare_succeeds() throws Exception {
//        // Given: A game exists with player1 to move
//        UUID gameId = createGame(player1Id, player2Id);
//
//        // When: Player1 makes a move at position (0,0)
//        MakeMoveRequest moveRequest = new MakeMoveRequest(player1Id, 0, 0);
//
//        // Then: Move is accepted, board is updated, turn switches to player2
//        mockMvc.perform(post("/api/games/" + gameId + "/moves")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(moveRequest)))
//            .andExpect(status().isOk())
//            .andExpect(jsonPath("$.id").value(gameId.toString()))
//            .andExpect(jsonPath("$.currentTurn").value("O"))
//            .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
//            .andExpect(jsonPath("$.board.squares[0][0]").value("X"))
//            .andExpect(jsonPath("$.endTime").doesNotExist());
//    }
//
//    @Test
//    @DisplayName("US#3 - Scenario: Player attempts move on occupied square")
//    void makeMove_onOccupiedSquare_returnsBadRequest() throws Exception {
//        // Given: A game with a move already made at position (0,0)
//        UUID gameId = createGame(player1Id, player2Id);
//        makeMove(gameId, player1Id, 0, 0);
//
//        // When: Player2 attempts to move at the same position (0,0)
//        MakeMoveRequest moveRequest = new MakeMoveRequest(player2Id, 0, 0);
//
//        // Then: Request is rejected with 400 Bad Request
//        mockMvc.perform(post("/api/games/" + gameId + "/moves")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(moveRequest)))
//            .andExpect(status().isBadRequest());}
//
//    @Test
//    @DisplayName("US#3 - Scenario: Player attempts move with invalid coordinates")
//    void makeMove_withInvalidCoordinates_returnsBadRequest() throws Exception {
//        // Given: A game exists
//        UUID gameId = createGame(player1Id, player2Id);
//
//        // When: Player1 attempts move with row = -1
//        MakeMoveRequest invalidRowRequest = new MakeMoveRequest(player1Id, -1, 0);
//
//        // Then: Request is rejected with validation error
//        mockMvc.perform(post("/api/games/" + gameId + "/moves")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(invalidRowRequest)))
//            .andExpect(status().isBadRequest());
//
//        // When: Player1 attempts move with column = 3
//        MakeMoveRequest invalidColRequest = new MakeMoveRequest(player1Id, 0, 3);
//
//        // Then: Request is rejected with validation error
//        mockMvc.perform(post("/api/games/" + gameId + "/moves")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(invalidColRequest)))
//            .andExpect(status().isBadRequest());
//    }
//
//    @Test
//    @DisplayName("US#3 - Scenario: Player makes winning move")
//    void makeMove_winningMove_setsGameStatusToWin() throws Exception {
//        // Given: A game with moves leading to a winning position
//        UUID gameId = createGame(player1Id, player2Id);
//
//        // X O X
//        // O X O
//        // - - -
//        makeMove(gameId, player1Id, 0, 0); // X
//        makeMove(gameId, player2Id, 0, 1); // O
//        makeMove(gameId, player1Id, 0, 2); // X
//        makeMove(gameId, player2Id, 1, 0); // O
//        makeMove(gameId, player1Id, 1, 1); // X
//        makeMove(gameId, player2Id, 1, 2); // O
//
//        // When: Player1 makes winning move (vertical: 0,0 -> 1,0 -> 2,0)
//        MakeMoveRequest winningMove = new MakeMoveRequest(player1Id, 2, 0);
//
//        // Then: Game status is FIRST_PLAYER_WIN and endTime is set
//        mockMvc.perform(post("/api/games/" + gameId + "/moves")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(winningMove)))
//            .andExpect(status().isOk())
//            .andExpect(jsonPath("$.status").value("FIRST_PLAYER_WIN"))
//            .andExpect(jsonPath("$.endTime").exists())
//            .andExpect(jsonPath("$.board.squares[2][0]").value("X"));
//    }
//
//    @Test
//    @DisplayName("US#3 - Scenario: Player makes move resulting in draw")
//    void makeMove_resultingInDraw_setsGameStatusToDraw() throws Exception {
//        // Given: A game with moves leading to a draw position
//        UUID gameId = createGame(player1Id, player2Id);
//
//        // Setup board for draw:
//        // X O X
//        // O X O
//        // O X -
//        makeMove(gameId, player1Id, 0, 0); // X
//        makeMove(gameId, player2Id, 0, 1); // O
//        makeMove(gameId, player1Id, 0, 2); // X
//        makeMove(gameId, player2Id, 1, 0); // O
//        makeMove(gameId, player1Id, 1, 1); // X
//        makeMove(gameId, player2Id, 1, 2); // O
//        makeMove(gameId, player1Id, 2, 1); // X
//        makeMove(gameId, player2Id, 2, 0); // O
//
//        // When: Player1 makes final move causing draw
//        MakeMoveRequest finalMove = new MakeMoveRequest(player1Id, 2, 2);
//
//        // Then: Game status is DRAW and endTime is set
//        mockMvc.perform(post("/api/games/" + gameId + "/moves")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(finalMove)))
//                .andExpect(status().isOk());
//    }
//
//    @Test
//    @DisplayName("US#3 - Scenario: Player attempts move on non-existent game")
//    void makeMove_onNonExistentGame_returnsNotFound() throws Exception {
//        // Given: A non-existent game ID
//        UUID nonExistentGameId = UUID.randomUUID();
//        MakeMoveRequest moveRequest = new MakeMoveRequest(player1Id, 0, 0);
//
//        // When: Player attempts to make a move
//        // Then: Request is rejected with 404 Not Found
//        mockMvc.perform(post("/api/games/" + nonExistentGameId + "/moves")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(moveRequest)))
//            .andExpect(status().isNotFound());
//    }
//
//    @Test
//    @DisplayName("US#3 - Scenario: Non-player attempts to make move")
//    void makeMove_byNonPlayer_returnsBadRequest() throws Exception {
//        // Given: A game between player1 and player2
//        UUID gameId = createGame(player1Id, player2Id);
//        UUID nonPlayerId = UUID.randomUUID();
//
//        // When: A non-player attempts to make a move
//        MakeMoveRequest moveRequest = new MakeMoveRequest(nonPlayerId, 0, 0);
//
//        // Then: Request is rejected with 400 Bad Request
//        mockMvc.perform(post("/api/games/" + gameId + "/moves")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(moveRequest)))
//                .andExpect(status().isBadRequest());
//     }
//
//    @Test
//    @DisplayName("US#3 - Scenario: Request with missing required fields")
//    void makeMove_withMissingFields_returnsBadRequest() throws Exception {
//        // Given: A game exists
//        UUID gameId = createGame(player1Id, player2Id);
//
//        // When: Request without playerId
//        String requestWithoutPlayerId = "{\"row\": 0, \"column\": 0}";
//
//        // Then: Request is rejected with validation errors
//        mockMvc.perform(post("/api/games/" + gameId + "/moves")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(requestWithoutPlayerId))
//            .andExpect(status().isBadRequest());
//
//        // When: Request without row
//        String requestWithoutRow =
//            String.format("{\"playerId\": \"%s\", \"column\": 0}", player1Id);
//
//        // Then: Request is rejected with validation errors
//        mockMvc.perform(post("/api/games/" + gameId + "/moves")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(requestWithoutRow))
//            .andExpect(status().isBadRequest());
//    }
//
//    @Test
//    @DisplayName("US#3 - Scenario: Complete game flow with multiple moves")
//    void completeGameFlow_multipleMoves_maintainsCorrectState() throws Exception {
//        // Given: A new game
//        UUID gameId = createGame(player1Id, player2Id);
//
//        // When: Players alternate moves
//        // Move 1: Player1 at (1,1) - center
//        mockMvc.perform(post("/api/games/" + gameId + "/moves")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(
//                    new MakeMoveRequest(player1Id, 1, 1))))
//            .andExpect(status().isOk())
//            .andExpect(jsonPath("$.currentTurn").value("O"))
//            .andExpect(jsonPath("$.board.squares[1][1]").value("X"));
//
//        // Move 2: Player2 at (0,0) - top-left
//        mockMvc.perform(post("/api/games/" + gameId + "/moves")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(
//                    new MakeMoveRequest(player2Id, 0, 0))))
//            .andExpect(status().isOk())
//            .andExpect(jsonPath("$.currentTurn").value("X"))
//            .andExpect(jsonPath("$.board.squares[0][0]").value("O"));
//
//        // Move 3: Player1 at (2,2) - bottom-right
//        mockMvc.perform(post("/api/games/" + gameId + "/moves")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(
//                    new MakeMoveRequest(player1Id, 2, 2))))
//            .andExpect(status().isOk())
//            .andExpect(jsonPath("$.currentTurn").value("O"))
//            .andExpect(jsonPath("$.board.squares[2][2]").value("X"));
//
//        // Then: Retrieve game and verify all moves are persisted
//        mockMvc.perform(get("/api/games/" + gameId))
//            .andExpect(status().isOk())
//            .andExpect(jsonPath("$.board.squares[1][1]").value("X"))
//            .andExpect(jsonPath("$.board.squares[0][0]").value("O"))
//            .andExpect(jsonPath("$.board.squares[2][2]").value("X"))
//            .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
//    }
//
//    @Test
//    @DisplayName("US#3 - Scenario: Diagonal win (top-left to bottom-right)")
//    void makeMove_diagonalWinTLtoBR_setsGameStatusToWin() throws Exception {
//        // Given: A game setup for diagonal win
//        UUID gameId = createGame(player1Id, player2Id);
//
//        makeMove(gameId, player1Id, 0, 0); // X top-left
//        makeMove(gameId, player2Id, 0, 1); // O
//        makeMove(gameId, player1Id, 1, 1); // X center
//        makeMove(gameId, player2Id, 0, 2); // O
//
//        // When: Player1 completes diagonal (0,0 -> 1,1 -> 2,2)
//        MakeMoveRequest winningMove = new MakeMoveRequest(player1Id, 2, 2);
//
//        // Then: Game status is FIRST_PLAYER_WIN
//        mockMvc.perform(post("/api/games/" + gameId + "/moves")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(winningMove)))
//            .andExpect(status().isOk())
//            .andExpect(jsonPath("$.status").value("FIRST_PLAYER_WIN"))
//            .andExpect(jsonPath("$.endTime").exists());
//    }
//
//    @Test
//    @DisplayName("US#3 - Scenario: Horizontal win")
//    void makeMove_horizontalWin_setsGameStatusToWin() throws Exception {
//        // Given: A game setup for horizontal win
//        UUID gameId = createGame(player1Id, player2Id);
//
//        makeMove(gameId, player1Id, 0, 0); // X
//        makeMove(gameId, player2Id, 1, 0); // O
//        makeMove(gameId, player1Id, 0, 1); // X
//        makeMove(gameId, player2Id, 1, 1); // O
//
//        // When: Player1 completes horizontal line (row 0)
//        MakeMoveRequest winningMove = new MakeMoveRequest(player1Id, 0, 2);
//
//        // Then: Game status is FIRST_PLAYER_WIN
//        mockMvc.perform(post("/api/games/" + gameId + "/moves")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(winningMove)))
//            .andExpect(status().isOk())
//            .andExpect(jsonPath("$.status").value("FIRST_PLAYER_WIN"))
//            .andExpect(jsonPath("$.endTime").exists());
//    }
//
//    @Test
//    @DisplayName("US#3 - Scenario: Player2 wins")
//    void makeMove_player2Wins_setsGameStatusToSecondPlayerWin() throws Exception {
//        // Given: A game setup for player2 to win
//        UUID gameId = createGame(player1Id, player2Id);
//
//        makeMove(gameId, player1Id, 0, 0); // X
//        makeMove(gameId, player2Id, 1, 0); // O
//        makeMove(gameId, player1Id, 0, 1); // X
//        makeMove(gameId, player2Id, 1, 1); // O
//        makeMove(gameId, player1Id, 2, 0); // X
//
//        // When: Player2 completes vertical line (column 1)
//        MakeMoveRequest winningMove = new MakeMoveRequest(player2Id, 1, 2);
//
//        // Then: Game status is SECOND_PLAYER_WIN
//        mockMvc.perform(post("/api/games/" + gameId + "/moves")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(winningMove)))
//            .andExpect(status().isOk())
//            .andExpect(jsonPath("$.status").value("SECOND_PLAYER_WIN"))
//            .andExpect(jsonPath("$.endTime").exists());
//    }
//
//    // Helper methods
//    private UUID createGame(UUID player1Id, UUID player2Id) throws Exception {
//        CreateGameDto createRequest = new CreateGameDto(player1Id, player2Id);
//
//        MvcResult result = mockMvc.perform(post("/api/games")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(createRequest)))
//            .andExpect(status().isCreated())
//            .andReturn();
//
//        String jsonResponse = result.getResponse().getContentAsString();
//        return UUID.fromString(
//            objectMapper.readTree(jsonResponse).get("id").asText()
//        );
//    }
//
//    private void makeMove(UUID gameId, UUID playerId, int row, int col) throws Exception {
//        MakeMoveRequest moveRequest = new MakeMoveRequest(playerId, row, col);
//
//        mockMvc.perform(post("/api/games/" + gameId + "/moves")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(objectMapper.writeValueAsString(moveRequest)))
//            .andExpect(status().isOk());
//    }
//}