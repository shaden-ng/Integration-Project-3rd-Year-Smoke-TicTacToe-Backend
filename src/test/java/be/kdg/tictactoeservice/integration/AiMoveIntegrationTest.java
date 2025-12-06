//package be.kdg.tictactoeservice.integration;
//
//import be.kdg.tictactoeservice.api.dto.AiPlayerResponse;
//import be.kdg.tictactoeservice.application.AiPlayerServiceClient;
//import io.restassured.RestAssured;
//import io.restassured.http.ContentType;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.mockito.Mockito;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.boot.test.context.TestConfiguration;
//import org.springframework.boot.test.web.server.LocalServerPort;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Primary;
//import org.springframework.test.context.DynamicPropertyRegistry;
//import org.springframework.test.context.DynamicPropertySource;
//import org.testcontainers.containers.PostgreSQLContainer;
//import org.testcontainers.junit.jupiter.Container;
//import org.testcontainers.junit.jupiter.Testcontainers;
//
//import java.util.UUID;
//
//import static io.restassured.RestAssured.given;
//import static org.hamcrest.Matchers.*;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.Mockito.when;
//
//@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
//@Testcontainers
//class AiMoveIntegrationTest {
//
//    @LocalServerPort
//    private int port;
//
////    @TestConfiguration
////    static class TestConfig {
////        @Bean
////        @Primary
////        public AiPlayerServiceClient aiPlayerServiceClient() {
////            return Mockito.mock(AiPlayerServiceClient.class);
////        }
////    }
//
//    @Autowired
//    private AiPlayerServiceClient aiPlayerServiceClient;
//
//    @BeforeEach
//    void setUp() {
//        RestAssured.port = port;
//        RestAssured.basePath = "/api/games";
//    }
//
//    @Test
//    void makeAiMove_shouldReturn200_whenGameExistsAndAiResponds() {
//        // Given - Create a game
//        UUID player1Id = UUID.randomUUID();
//        UUID player2Id = UUID.randomUUID();
//
//        String gameId = given()
//                .contentType(ContentType.JSON)
//                .body("""
//                        {
//                            "player1Id": "%s",
//                            "player2Id": "%s"
//                        }
//                        """.formatted(player1Id, player2Id))
//                .when()
//                .post()
//                .then()
//                .statusCode(201)
//                .extract()
//                .path("id");
//
//        // Player 1 makes first move
//        given()
//                .contentType(ContentType.JSON)
//                .body("""
//                        {
//                            "playerId": "%s",
//                            "row": 0,
//                            "column": 0
//                        }
//                        """.formatted(player1Id))
//                .when()
//                .post("/{gameId}/moves", gameId)
//                .then()
//                .statusCode(200);
//
//        // Mock AI response - AI service decides where to play (we just mock any valid response)
//        when(aiPlayerServiceClient.getAiMove(any()))
//                .thenReturn(new AiPlayerResponse("TICTACTOE", "IN_PROGRESS",1, 1));
//
//        // When & Then - AI makes move
//        given()
//                .contentType(ContentType.JSON)
//                .when()
//                .post("/{gameId}/ai-move", gameId)
//                .then()
//                .statusCode(200)
//                .body("id", equalTo(gameId))
//                .body("currentTurn", equalTo("X"))
//                .body("board.squares[1][1]", equalTo("O"))
//                .body("board.squares[0][0]", equalTo("X"));
//    }
//
//    @Test
//    void makeAiMove_shouldReturn404_whenGameDoesNotExist() {
//        // Given
//        UUID nonExistentGameId = UUID.randomUUID();
//
//        // When & Then
//        given()
//                .contentType(ContentType.JSON)
//                .when()
//                .post("/{gameId}/ai-move", nonExistentGameId)
//                .then()
//                .statusCode(404)
//                .body("message", containsString(nonExistentGameId.toString()));
//    }
//
//    @Test
//    void makeAiMove_shouldPlaceAiMoveOnBoard_whereverAiDecides() {
//        // Given - Create game with two players
//        UUID player1Id = UUID.randomUUID();
//        UUID player2Id = UUID.randomUUID();
//
//        String gameId = given()
//                .contentType(ContentType.JSON)
//                .body("""
//                        {
//                            "player1Id": "%s",
//                            "player2Id": "%s"
//                        }
//                        """.formatted(player1Id, player2Id))
//                .when()
//                .post()
//                .then()
//                .statusCode(201)
//                .extract()
//                .path("id");
//
//        // Player 1 (X) moves at position (2, 2)
//        given()
//                .contentType(ContentType.JSON)
//                .body("""
//                        {
//                            "playerId": "%s",
//                            "row": 2,
//                            "column": 2
//                        }
//                        """.formatted(player1Id))
//                .when()
//                .post("/{gameId}/moves", gameId)
//                .then()
//                .statusCode(200);
//
//        // Mock AI deciding to play at (0, 0)
//        when(aiPlayerServiceClient.getAiMove(any()))
//                .thenReturn(new AiPlayerResponse("TICTACTOE", "IN_PROGRESS",0, 0));
//
//        // When & Then - Verify AI's chosen move is placed
//        given()
//                .contentType(ContentType.JSON)
//                .when()
//                .post("/{gameId}/ai-move", gameId)
//                .then()
//                .statusCode(200)
//                .body("board.squares[0][0]", equalTo("O"))
//                .body("board.squares[2][2]", equalTo("X"))
//                .body("board.squares[1][1]", equalTo("EMPTY"));
//    }
//
//    @Test
//    void makeAiMove_shouldUpdateCurrentTurn_afterMove() {
//        // Given
//        UUID player1Id = UUID.randomUUID();
//        UUID player2Id = UUID.randomUUID();
//
//        String gameId = given()
//                .contentType(ContentType.JSON)
//                .body("""
//                        {
//                            "player1Id": "%s",
//                            "player2Id": "%s"
//                        }
//                        """.formatted(player1Id, player2Id))
//                .when()
//                .post()
//                .then()
//                .statusCode(201)
//                .body("currentTurn", equalTo("X"))
//                .extract()
//                .path("id");
//
//        // Player 1 makes move
//        given()
//                .contentType(ContentType.JSON)
//                .body("""
//                        {
//                            "playerId": "%s",
//                            "row": 1,
//                            "column": 1
//                        }
//                        """.formatted(player1Id))
//                .when()
//                .post("/{gameId}/moves", gameId)
//                .then()
//                .statusCode(200)
//                .body("currentTurn", equalTo("O"));
//
//        // Mock AI response
//        when(aiPlayerServiceClient.getAiMove(any()))
//                .thenReturn(new AiPlayerResponse("TICTACTOE", "IN_PROGRESS",0, 0));
//
//        // When & Then - AI moves, turn should go back to X
//        given()
//                .contentType(ContentType.JSON)
//                .when()
//                .post("/{gameId}/ai-move", gameId)
//                .then()
//                .statusCode(200)
//                .body("currentTurn", equalTo("X"));
//    }
//
//    @Test
//    void makeAiMove_shouldWorkInGameSequence_withAlternatingTurns() {
//        // Given
//        UUID player1Id = UUID.randomUUID();
//        UUID player2Id = UUID.randomUUID();
//
//        String gameId = given()
//                .contentType(ContentType.JSON)
//                .body("""
//                        {
//                            "player1Id": "%s",
//                            "player2Id": "%s"
//                        }
//                        """.formatted(player1Id, player2Id))
//                .when()
//                .post()
//                .then()
//                .statusCode(201)
//                .extract()
//                .path("id");
//
//        // Player 1 (X) plays (0,0)
//        given()
//                .contentType(ContentType.JSON)
//                .body("""
//                        {
//                            "playerId": "%s",
//                            "row": 0,
//                            "column": 0
//                        }
//                        """.formatted(player1Id))
//                .post("/{gameId}/moves", gameId)
//                .then()
//                .statusCode(200);
//
//        // AI (O) responds - mocking AI's decision
//        when(aiPlayerServiceClient.getAiMove(any()))
//                .thenReturn(new AiPlayerResponse("TICTACTOE", "IN_PROGRESS",1, 1));
//
//        given()
//                .post("/{gameId}/ai-move", gameId)
//                .then()
//                .statusCode(200)
//                .body("board.squares[1][1]", equalTo("O"));
//
//        // Player 1 (X) plays (0,1)
//        given()
//                .contentType(ContentType.JSON)
//                .body("""
//                        {
//                            "playerId": "%s",
//                            "row": 0,
//                            "column": 1
//                        }
//                        """.formatted(player1Id))
//                .post("/{gameId}/moves", gameId)
//                .then()
//                .statusCode(200);
//
//        // AI (O) responds again - mocking AI's next decision
//        when(aiPlayerServiceClient.getAiMove(any()))
//                .thenReturn(new AiPlayerResponse("TICTACTOE", "IN_PROGRESS",2, 2));
//
//        // When & Then - Verify all moves are correctly placed
//        given()
//                .post("/{gameId}/ai-move", gameId)
//                .then()
//                .statusCode(200)
//                .body("board.squares[0][0]", equalTo("X"))
//                .body("board.squares[0][1]", equalTo("X"))
//                .body("board.squares[1][1]", equalTo("O"))
//                .body("board.squares[2][2]", equalTo("O"))
//                .body("currentTurn", equalTo("X"));
//    }
//
//    @Test
//    void makeAiMove_shouldPersistAiMove_whenRetrievingGameAfterwards() {
//        // Given
//        UUID player1Id = UUID.randomUUID();
//        UUID player2Id = UUID.randomUUID();
//
//        String gameId = given()
//                .contentType(ContentType.JSON)
//                .body("""
//                        {
//                            "player1Id": "%s",
//                            "player2Id": "%s"
//                        }
//                        """.formatted(player1Id, player2Id))
//                .when()
//                .post()
//                .then()
//                .statusCode(201)
//                .extract()
//                .path("id");
//
//        // Player 1 makes move
//        given()
//                .contentType(ContentType.JSON)
//                .body("""
//                        {
//                            "playerId": "%s",
//                            "row": 0,
//                            "column": 0
//                        }
//                        """.formatted(player1Id))
//                .post("/{gameId}/moves", gameId)
//                .then()
//                .statusCode(200);
//
//        // Mock AI service response - AI decides where to play
//        when(aiPlayerServiceClient.getAiMove(any()))
//                .thenReturn(new AiPlayerResponse("TICTACTOE", "IN_PROGRESS",1, 1));
//
//        given()
//                .post("/{gameId}/ai-move", gameId)
//                .then()
//                .statusCode(200);
//
//        // When & Then - Retrieve game and verify AI's move was persisted
//        given()
//                .when()
//                .get("/{gameId}", gameId)
//                .then()
//                .statusCode(200)
//                .body("board.squares[1][1]", equalTo("O"))
//                .body("board.squares[0][0]", equalTo("X"));
//    }
//}