package org.dio.service;

import lombok.AllArgsConstructor;
import org.dio.dto.BoardDetailsDTO;
import org.dio.persistance.dao.BoardColumnDAO;
import org.dio.persistance.dao.BoardDAO;
import org.dio.persistance.entity.BoardEntity;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

@AllArgsConstructor
public class BoardQueryService {

    private final Connection connection;

    public Optional<BoardEntity> findById(final Long id) throws SQLException {
        var dao = new BoardDAO(connection);
        var boardColumnDao = new BoardColumnDAO(connection);
        var optional = dao.findById(id);

        if (optional.isPresent()) {
            BoardEntity entity = optional.get();
            entity.setBoardColumns(boardColumnDao.findByBoardId(entity.getId()));
            return Optional.of(entity);
        }

        return Optional.empty();
    }

    public Optional<BoardDetailsDTO> showBoardDetails(final long id) throws SQLException {
        var dao = new BoardDAO(connection);
        var boardColumnDao = new BoardColumnDAO(connection);
        var optional = dao.findById(id);

        if (optional.isPresent()) {
            BoardEntity entity = optional.get();
            var columns = boardColumnDao.findByBoardIdWithDetails(entity.getId());

            var dto = new BoardDetailsDTO(entity.getId(), entity.getName(), columns);

            return Optional.of(dto);
        }

        return Optional.empty();
    }
}
