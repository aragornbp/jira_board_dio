package org.dio.persistance.dao;

import lombok.AllArgsConstructor;
import org.dio.dto.CardDetailsDTO;
import org.dio.persistance.entity.CardEntity;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static java.util.Objects.nonNull;
import static org.dio.persistance.converter.OffsetDateTimeConverter.toOffSetDateTime;

@AllArgsConstructor
public class CardDAO {

    private final Connection connection;

    public CardEntity insert(final CardEntity entity) throws SQLException {
        var sql = "INSERT INTO CARDS (title, description, board_column_id) VALUES (?, ?, ?) RETURNING id";
        try(
            var statement = connection.prepareStatement(sql);
            ) {

            var i = 1;

            statement.setString(i ++, entity.getTitle());
            statement.setString(i ++, entity.getDescription());
            statement.setLong(i, entity.getBoardColumn().getId());

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    entity.setId(rs.getLong("id"));
                }
            }
            return entity;
        }
    }

    public void moveToColumn(final Long columnId, final Long cardId) throws SQLException {
        var sql = "UPDATE CARDS SET board_column_id = ? WHERE id = ?";

        try (
            var statement = connection.prepareStatement(sql);
            ) {
            var i = 1;
            statement.setLong(i ++, columnId);
            statement.setLong(i, cardId);
            statement.executeUpdate();
        }
    }

    public Optional<CardDetailsDTO> findById(final Long cardId) throws SQLException {
        var sql= """
                SELECT
                   c.id,
                   c.title,
                   c.description,
                   b.blocked_at as blocked_at,
                   b.block_reason as block_reason,
                   c.board_column_id as board_column_id,
                   bc.name as bc_name,
                   (
                       SELECT COUNT(*)
                       FROM blocks sub_b
                       WHERE sub_b.card_id = c.id
                   ) AS blocks_amount
               FROM cards c
               LEFT JOIN blocks b ON b.card_id = c.id AND b.unblocked_at IS NULL
               INNER JOIN boards_columns bc ON bc.id = c.board_column_id
               WHERE c.id = ?
               """;

        try (
                var statement = connection.prepareStatement(sql)
            ) {
            statement.setLong(1, cardId);
            statement.executeQuery();

            var resultSet = statement.getResultSet();

            if (resultSet.next()) {

                var dto = new CardDetailsDTO(
                        resultSet.getLong("id"),
                        resultSet.getString("title"),
                        resultSet.getString("description"),
                        nonNull(resultSet.getString("block_reason")),
                        toOffSetDateTime(resultSet.getTimestamp("blocked_at")),
                        resultSet.getString("block_reason"),
                        resultSet.getInt("blocks_amount"),
                        resultSet.getLong("board_column_id"),
                        resultSet.getString("bc_name")
                );

                return Optional.of(dto);
            }
        }
        return Optional.empty();
    }

    public List<CardEntity> findCardsByColumnId(Long columnId) throws SQLException {
        List<CardEntity> cards = new ArrayList<>();
        var sql = "SELECT id, title, description FROM cards WHERE board_column_id = ?";

        try (var statement = connection.prepareStatement(sql)) {
            statement.setLong(1, columnId);
            var resultSet = statement.executeQuery();

            while (resultSet.next()) {
                var card = new CardEntity();
                card.setId(resultSet.getLong("id"));
                card.setTitle(resultSet.getString("title"));
                card.setDescription(resultSet.getString("description"));

                // Opcional: se quiser relacionar o card de volta com a coluna:
                // card.setBoardColumn(...);

                cards.add(card);
            }
        }

        return cards;
    }

}
