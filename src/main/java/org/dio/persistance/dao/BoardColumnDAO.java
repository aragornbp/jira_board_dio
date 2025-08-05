package org.dio.persistance.dao;

import lombok.RequiredArgsConstructor;
import org.dio.dto.BoardColumnDTO;
import org.dio.persistance.entity.BoardColumnEntity;
import org.dio.persistance.entity.BoardColumnKindEnum;
import org.dio.persistance.entity.CardEntity;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class BoardColumnDAO {

    private final Connection connection;

    public BoardColumnEntity insert(final BoardColumnEntity entity) throws SQLException {

        var sql = "INSERT INTO BOARDS_COLUMNS (name, \"order\", kind, board_id) VALUES (?, ?, ?, ?) RETURNING id";

        try(
            PreparedStatement statement = connection.prepareStatement(sql);
        ){
            var i = 1;
            statement.setString(i ++, entity.getName());
            statement.setInt(i ++, entity.getOrder());
            statement.setString(i ++, entity.getKind().name());
            statement.setLong(i, entity.getBoard().getId());

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    entity.setId(rs.getLong("id"));
                }
            }
            return entity;

        }
    }

    public List<BoardColumnEntity> findByBoardId(final Long boardId) throws SQLException {

        List<BoardColumnEntity> entities = new ArrayList<>();
        var sql = "SELECT id, name, \"order\", kind FROM BOARDS_COLUMNS WHERE board_id = ? ORDER BY \"order\"";


        try(
                PreparedStatement statement = connection.prepareStatement(sql);
        ){
            statement.setLong(1, boardId);
            statement.executeQuery();

            var resultSet = statement.getResultSet();

            var cardDao = new CardDAO(connection);

            while (resultSet.next()) {
                var entity = new BoardColumnEntity();

                entity.setId(resultSet.getLong("id"));
                entity.setName(resultSet.getString("name"));
                entity.setOrder(resultSet.getInt("order"));
                entity.setKind(BoardColumnKindEnum.findByName(resultSet.getString("kind")));

                var cards = cardDao.findCardsByColumnId(entity.getId());
                entity.setCards(cards);

                entities.add(entity);
            }
        }

        return entities;
    }

    public List<BoardColumnDTO> findByBoardIdWithDetails(final Long boardId) throws SQLException {

        List<BoardColumnDTO> dtos = new ArrayList<>();
        var sql = """
        SELECT id,
          name,
          kind,
          (SELECT COUNT(c.id) FROM CARDS c WHERE c.board_column_id = bc.id) AS cards_amount
        FROM BOARDS_COLUMNS bc
        WHERE board_id = ?
        ORDER BY "order"
        """;

        try(
                PreparedStatement statement = connection.prepareStatement(sql);
        ){
            statement.setLong(1, boardId);
            statement.executeQuery();

            var resultSet = statement.getResultSet();

            while (resultSet.next()) {
                var dto = new BoardColumnDTO(
                        resultSet.getLong("id"),
                        resultSet.getString("name"),
                        BoardColumnKindEnum.findByName(resultSet.getString("kind")),
                        resultSet.getInt("cards_amount")
                );

                dtos.add(dto);
            }
        }

        return dtos;
    }

    public Optional<BoardColumnEntity> findById(final Long boardId) throws SQLException {
        var sql = """
        SELECT 
            name, 
            kind,
            c.id as card_id,
            c.title as card_title,
            c.description as card_description
        FROM BOARDS_COLUMNS bc
        LEFT JOIN CARDS c on c.board_column_id = bc.id
        WHERE bc.id = ?
        """;

        try(
            PreparedStatement statement = connection.prepareStatement(sql);
        ){
            statement.setLong(1, boardId);
            statement.executeQuery();

            var resultSet = statement.getResultSet();

            if (resultSet.next()) {
                var entity = new BoardColumnEntity();
                entity.setName(resultSet.getString("name"));
                entity.setKind(BoardColumnKindEnum.findByName(resultSet.getString("kind")));

                do{
                    if (resultSet.getString("card_title") == null) {
                        break;
                    }
                    var card = new CardEntity();
                    card.setId(resultSet.getLong("card_id"));
                    card.setTitle(resultSet.getString("card_title"));
                    card.setDescription(resultSet.getString("card_description"));

                    entity.getCards().add(card);
                } while (resultSet.next());

                return Optional.of(entity);
            }

            return Optional.empty();
        }
    }

}
