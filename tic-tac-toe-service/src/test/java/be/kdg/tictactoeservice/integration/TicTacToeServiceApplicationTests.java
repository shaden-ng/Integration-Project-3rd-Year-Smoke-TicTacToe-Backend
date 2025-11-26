package be.kdg.tictactoeservice.integration;

import be.kdg.tictactoeservice.TestContainerConfig;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestContainerConfig.class)
class TicTacToeServiceApplicationTests {
//TODO change to integrations tests later
    @Test
    void contextLoads() {
    }

}
