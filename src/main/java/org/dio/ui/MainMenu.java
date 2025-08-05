package org.dio.ui;

import org.dio.persistance.entity.BoardColumnEntity;
import org.dio.persistance.entity.BoardColumnKindEnum;
import org.dio.persistance.entity.BoardEntity;
import org.dio.service.BoardQueryService;
import org.dio.service.BoardService;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import static org.dio.persistance.config.ConnectionConfig.getConnection;
import static org.dio.persistance.entity.BoardColumnKindEnum.INITIAL;
import static org.dio.persistance.entity.BoardColumnKindEnum.PENDING;
import static org.dio.persistance.entity.BoardColumnKindEnum.FINAL;
import static org.dio.persistance.entity.BoardColumnKindEnum.CANCEL;

public class MainMenu {

    private final Scanner scanner = new Scanner(System.in);

    public void execute() throws SQLException {
        System.out.println("Bem vindo ao gerenciador de boads, escolha a opção desejada");

        var option = -1;

        while (true) {
            System.out.println("1-Criar um novo board");
            System.out.println("2-Selecionar um board");
            System.out.println("3-Excluir um board");
            System.out.println("4-Sair");

            option = scanner.nextInt();

            switch (option){
                case 1 -> createBoard();
                case 2 -> selectBoard();
                case 3 -> deleteBoard();
                case 4 -> System.exit(0);
                default -> System.out.println("opção inválida!");
            }
        }
    }

    private void createBoard() throws SQLException {
        var entity = new BoardEntity();

        System.out.println("Informe o nome do board que será adicionado");
        entity.setName(scanner.next());

        System.out.println("Seu board terá colunas além das 3 padrões? se sim informe quantas se não digite 0");
        var additionalColumns = scanner.nextInt();

        List<BoardColumnEntity> columns = new ArrayList<>();

        System.out.println("Informe o nome da coluna inicial do board");
        var initialColumnName = scanner.next();
        var initialColumn = createColumn(initialColumnName, INITIAL, 0);
        columns.add(initialColumn);

        for (int i=0; i < additionalColumns; i++) {
            System.out.println("Informe o nome da coluna de tarefa pendente do board");
            var pendingColumnName = scanner.next();
            var pendingColumn = createColumn(pendingColumnName, PENDING, i+1);
            columns.add(pendingColumn);
        }

        System.out.println("Informe o nome da coluna final do board");
        var finalColumnName = scanner.next();
        var finalColumn = createColumn(finalColumnName, FINAL, additionalColumns+1);
        columns.add(finalColumn);

        System.out.println("Informe o nome da coluna cancelamento do board");
        var cancelColumnName = scanner.next();
        var cancelColumn = createColumn(cancelColumnName, CANCEL, additionalColumns+2);
        columns.add(cancelColumn);

        entity.setBoardColumns(columns);

        try
            (var connection = getConnection())
        {
            var service = new BoardService(connection);
            service.insert(entity);
        }

    }

    private void selectBoard() throws SQLException {
        System.out.println("Informe o id do board que será selecionado");

        var id = scanner.nextLong();

        try
                (var connection = getConnection())
        {
            var queryService = new BoardQueryService(connection);
            var optional = queryService.findById(id);

            if (optional.isPresent()) {
                var boardMenu = new BoardMenu(optional.get());
                boardMenu.execute();
            } else {
                System.out.println("Não foi encontrado um board com esse id");
            }
        }

    }

    private void deleteBoard() throws SQLException {
        System.out.println("Informe o id do board que será excluido");

        var id = scanner.nextLong();

        try (
                Connection connection = getConnection()
        ) {
            var service = new BoardService(connection);
            if (service.delete(id)) {
                System.out.println("Objeto board deletado");
            } else {
                System.out.println("Não foi possível deletar");
            }
        }
    }

    private BoardColumnEntity createColumn(final String name, final BoardColumnKindEnum kind, final int order) {
        var boardColumn = new BoardColumnEntity();
        boardColumn.setName(name);
        boardColumn.setKind(kind);
        boardColumn.setOrder(order);

        return boardColumn;
    }
}
