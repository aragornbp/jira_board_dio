package org.dio.service;

import lombok.AllArgsConstructor;
import org.dio.dto.BoardColumnInfoDTO;
import org.dio.exception.CardBlockedException;
import org.dio.exception.CardFinishedExcpetion;
import org.dio.exception.EntityNotFoundException;
import org.dio.persistance.dao.BlockDAO;
import org.dio.persistance.dao.CardDAO;
import org.dio.persistance.entity.BoardColumnKindEnum;
import org.dio.persistance.entity.CardEntity;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

@AllArgsConstructor
public class CardService {

    private final Connection connection;

    public CardEntity insert(final CardEntity entity) throws SQLException {

        try {
            var dao = new CardDAO(connection);
            dao.insert(entity);
            connection.commit();

            return entity;
        } catch (SQLException ex) {
            connection.rollback();
            throw ex;
        }
    }

    public void moveToNextColumn(final Long cardId, final List<BoardColumnInfoDTO> boardColumnsInfo) throws SQLException {
        try {
            var dao = new CardDAO(connection);
            var optional = dao.findById(cardId);

            var dto = optional.orElseThrow(() -> new EntityNotFoundException("O card de id %s não foi encontrado".formatted(cardId)));

            if (dto.blocked()) {
                throw new CardBlockedException("O card de id %s não pode ser movido, pois está bloqueado".formatted(cardId));
            }

            var currentColumn = boardColumnsInfo.stream()
                    .filter(bc -> bc.id().equals(dto.columnId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("O card informado pertence a outro Board"));

            if (currentColumn.kind().equals(BoardColumnKindEnum.FINAL)) {
                throw new CardFinishedExcpetion("O card já foi finalizado");
            }

            var nextColumn = boardColumnsInfo.stream().filter(bc -> bc.order() == currentColumn.order() + 1)
                        .findFirst().orElseThrow(() -> new IllegalStateException("Card está cancelado"));

            dao.moveToColumn(nextColumn.id(), cardId);
            connection.commit();
        } catch (SQLException ex) {
            connection.rollback();
            throw ex;
        }
    }

    public void cancel(final Long cardId, final Long cancelColumnId, final List<BoardColumnInfoDTO> boardColumnsInfo) throws SQLException {
        try {
            var dao = new CardDAO(connection);
            var optional = dao.findById(cardId);

            var dto = optional.orElseThrow(() -> new EntityNotFoundException("O card de id %s não foi encontrado".formatted(cardId)));

            if (dto.blocked()) {
                throw new CardBlockedException("O card de id %s não pode ser movido, pois está bloqueado".formatted(cardId));
            }

            var currentColumn = boardColumnsInfo.stream()
                    .filter(bc -> bc.id().equals(dto.columnId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("O card informado pertence a outro Board"));

            if (currentColumn.kind().equals(BoardColumnKindEnum.FINAL)) {
                throw new CardFinishedExcpetion("O card já foi finalizado");
            }

            boardColumnsInfo.stream().filter(bc -> bc.order() == currentColumn.order() + 1)
                    .findFirst().orElseThrow(() -> new IllegalStateException("Card está cancelado"));

            dao.moveToColumn(cancelColumnId, cardId);
            connection.commit();

        } catch (SQLException ex) {
            connection.rollback();
            throw ex;
        }
    }

    public void block(final Long id, final String reason, final List<BoardColumnInfoDTO> boardColumnsInfo) throws SQLException {
        try {
            var dao = new CardDAO(connection);
            var optional = dao.findById(id);

            var dto = optional.orElseThrow(() -> new EntityNotFoundException("O card de id %s não foi encontrado".formatted(id)));

            if (dto.blocked()) {
                throw new CardBlockedException("O card de id %s já está bloqueado".formatted(id));
            }

            var currentColumn = boardColumnsInfo.stream()
                .filter(bc -> bc.id().equals(dto.columnId()))
                .findFirst()
                .orElseThrow();

            if (currentColumn.kind().equals(BoardColumnKindEnum.FINAL) || currentColumn.kind().equals(BoardColumnKindEnum.CANCEL)) {
                throw new IllegalStateException("O card está numa coluna %s e não pode ser bloqueado".formatted(currentColumn.kind()));
            }

            var blockDAO = new BlockDAO(connection);
            blockDAO.block(reason, id);

            connection.commit();
        } catch (SQLException ex) {
            connection.rollback();
            throw ex;
        }
    }

    public void unblock(final Long id, final String reason) throws SQLException {
        try {
            var dao = new CardDAO(connection);
            var optional = dao.findById(id);

            var dto = optional.orElseThrow(() -> new EntityNotFoundException("O card de id %s não foi encontrado".formatted(id)));

            if (!dto.blocked()) {
                throw new CardBlockedException("O card de id %s já está desbloqueado".formatted(id));
            }

            var blockDAO = new BlockDAO(connection);
            blockDAO.unblock(reason, id);

            connection.commit();
        } catch (SQLException ex) {
            connection.rollback();
            throw ex;
        }
    }
}
