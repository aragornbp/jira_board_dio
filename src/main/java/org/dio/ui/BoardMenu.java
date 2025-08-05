package org.dio.ui;


import lombok.AllArgsConstructor;
import org.dio.dto.BoardColumnInfoDTO;
import org.dio.persistance.entity.BoardColumnEntity;
import org.dio.persistance.entity.BoardEntity;
import org.dio.persistance.entity.CardEntity;
import org.dio.service.BoardColumnQueryService;
import org.dio.service.BoardQueryService;
import org.dio.service.CardQueryService;
import org.dio.service.CardService;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import static org.dio.persistance.config.ConnectionConfig.getConnection;

@AllArgsConstructor
public class BoardMenu {

    private final BoardEntity entity;

    private final Scanner scanner = new Scanner(System.in).useDelimiter("\n");

    public void execute() throws SQLException {
        System.out.println("OK");

        System.out.printf("Bem vindo ao %s, escolha a opção desejada\n", entity.getName());

        var option = -1;

        while (option != 9) {
            System.out.println("1-Criar um novo card");
            System.out.println("2-Mover um card");
            System.out.println("3-Bloquear um card");
            System.out.println("4-Desbloquear um card");
            System.out.println("5-Cancelar um card");
            System.out.println("6-Visualizar board");
            System.out.println("7-Visualizar colunas com cards");
            System.out.println("8-Visualizar card");
            System.out.println("9-Voltar para o menu anterior");
            System.out.println("10-Sair");

            option = scanner.nextInt();

            switch (option){
                case 1 -> createCard();
                case 2 -> moveCardToNextColumn();
                case 3 -> blockCard();
                case 4 -> unblockCard();
                case 5 -> cancelCard();
                case 6 -> showBoard();
                case 7 -> showColumn();
                case 8 -> showCard();
                case 9 -> System.out.println("Voltando para o menu anterior");
                case 10 -> System.exit(0);
                default -> System.out.println("opção inválida!");
            }
        }

    }

    private void createCard() throws SQLException {
        var card = new CardEntity();
        System.out.println("Informe o título do card");
        card.setTitle(scanner.next());

        System.out.println("Informe a descrição do card");
        card.setDescription(scanner.next());

        var initialColumn = entity.getInitialColumn();
        card.setBoardColumn(initialColumn);

        try (var connection = getConnection()) {
            new CardService(connection).insert(card);
        }

    }

    private void moveCardToNextColumn() throws SQLException {
        System.out.println("Informe o id do card que deseja mover para a próxima coluna");
        var cardId = scanner.nextLong();
        var boardColumnsInfo = entity.getBoardColumns().stream()
                .map(bc -> new BoardColumnInfoDTO(bc.getId(), bc.getOrder(), bc.getKind())).toList();

        try (
            var connection = getConnection();
            ) {
            new CardService(connection).moveToNextColumn(cardId, boardColumnsInfo);
        } catch (RuntimeException ex) {
            System.out.println(ex.getMessage());
        }

    }

    private void blockCard() throws SQLException {
        System.out.println("Informe o id do card que deseja bloquear");
        var cardId = scanner.nextLong();

        System.out.println("Informe o motivo do bloqueio do card");
        var reason = scanner.next();

        var boardColumnsInfo = entity.getBoardColumns().stream()
                .map(bc -> new BoardColumnInfoDTO(bc.getId(), bc.getOrder(), bc.getKind())).toList();


        try (
            var connection = getConnection();
            ){
            new CardService(connection).block(cardId, reason, boardColumnsInfo);
        } catch (RuntimeException ex) {
            System.out.println(ex.getMessage());
        }


    }

    private void unblockCard() throws SQLException {
        System.out.println("Informe o id do card que deseja desbloquear");
        var cardId = scanner.nextLong();

        System.out.println("Informe o motivo do desbloqueio do card");
        var reason = scanner.next();

        try (
                var connection = getConnection();
        ){
            new CardService(connection).unblock(cardId, reason);
        } catch (RuntimeException ex) {
            System.out.println(ex.getMessage());
        }

    }

    private void cancelCard() throws SQLException {
        System.out.println("Informe o id do card que deseja cancelar, mover para a coluna de cancelados");
        var cardId = scanner.nextLong();
        var cancelColumn = entity.getCancelColumn();
        var boardColumnsInfo = entity.getBoardColumns().stream()
                .map(bc -> new BoardColumnInfoDTO(bc.getId(), bc.getOrder(), bc.getKind())).toList();


        try (
            var connection = getConnection();
            ) {
            new CardService(connection).cancel(cardId, cancelColumn.getId(), boardColumnsInfo);
        } catch (RuntimeException ex) {
            System.out.println(ex.getMessage());
        }
    }

    private void showBoard() throws SQLException {
        try(
            var connection = getConnection()
            ) {
            var optional = new BoardQueryService(connection).showBoardDetails(entity.getId());

            optional.ifPresent(b -> {
                System.out.printf("Board [%s, %s]\n", b.id(), b.name());

                b.columns().forEach(c -> {
                    System.out.printf("Coluna [%s] tipo: [%s] tem %s cards\n", c.name(), c.kind(), c.cardsAmount());
                });
            });


        }
    }

    private void showColumn() throws SQLException {
        System.out.printf("Escolha uma coluna do Board %s\n", entity.getName());

        var columnsIds = entity.getBoardColumns().stream().map(BoardColumnEntity::getId).toList();
        var selectedColumn = -1L;

        while (!columnsIds.contains(selectedColumn)) {
            entity.getBoardColumns().forEach(c -> System.out.printf("%s - %s [%s]\n", c.getId(), c.getName(), c.getKind()));

            selectedColumn = scanner.nextLong();
        }

        try (
            var connection = getConnection();
            ) {
           var column = new BoardColumnQueryService(connection).findById(selectedColumn);

           column.ifPresent((co -> {
               System.out.printf("Coluna %s tipo %s\n", co.getName(), co.getKind());

               co.getCards().forEach(ca -> {
                   System.out.printf("Card %s - %s\nDescrição: %s\n", ca.getId(), ca.getTitle(), ca.getDescription());
               });
           }));
        }
    }

    private void showCard() throws SQLException {
        List<Long> cardsIds = new ArrayList<>();
        entity.getBoardColumns().forEach(bc -> bc.getCards().forEach(c -> cardsIds.add(c.getId())));

        System.out.printf("Esses são os cards: %s - do Board %s\n", cardsIds, entity.getName());


        System.out.println("Informe o id do card que deseja visualizar");
        var selectedCardId = scanner.nextLong();

        while(!cardsIds.contains(selectedCardId)) {
            System.out.println("ID inválido. Por favor, informe um dos seguintes IDs: " + cardsIds);
            selectedCardId = scanner.nextLong();
        }

        try (
            var connection = getConnection();
            ) {
            new CardQueryService(connection).findById(selectedCardId).ifPresent(
                c -> {
                   System.out.printf("Card %s - %s.\n", c.id(), c.title());
                   System.out.printf("Descrição: %s\n", c.description());
                   System.out.println(c.blocked() ? "Está bloqueado. Motivo: " + c.blockReason() : "Não está bloqueado");
                   System.out.printf("Já foi bloqueado %s vezes\n", c.blocksAmount());
                   System.out.printf("Está no momento na coluna %s - %s\n", c.columnId(), c.columnName());
                });
        };
    }
}
