package ru.sfedu.corp.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import ru.sfedu.corp.beans.RequestComment;
import ru.sfedu.corp.exception.AppException;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractRequestCommentDao {
    private static final Logger log = LogManager.getLogger(AbstractRequestCommentDao.class);
    protected List<RequestComment> comments = new ArrayList<>();
    private long nextId = 1;

    public void addRequestComment(RequestComment comment) throws AppException {
        try {
            log.debug("AbstractRequestCommentDao.addRequestComment: добавление комментария");
            if (comment.getId() == null) {
                comment.setId(nextId++);
            }
            comments.add(comment);
            log.info("AbstractRequestCommentDao.addRequestComment: комментарий добавлен с ID=" + comment.getId());
        } catch (Exception e) {
            log.error("AbstractRequestCommentDao.addRequestComment: ошибка - " + e.getMessage());
            throw new AppException("Не удалось добавить комментарий", e);
        }
    }

    public RequestComment getRequestCommentById(long id) throws AppException {
        log.debug("AbstractRequestCommentDao.getRequestCommentById: поиск по ID=" + id);
        for (RequestComment c : comments) {
            if (c.getId() != null && c.getId().equals(id)) {
                return c;
            }
        }
        throw new AppException("Комментарий с ID=" + id + " не найден");
    }

    public List<RequestComment> getAllRequestComments() throws AppException {
        log.debug("AbstractRequestCommentDao.getAllRequestComments: получение всех комментариев");
        return new ArrayList<>(comments);
    }

    public List<RequestComment> findCommentsByRequest(long requestId) throws AppException {
        log.debug("AbstractRequestCommentDao.findCommentsByRequest: поиск комментариев заявки ID=" + requestId);
        List<RequestComment> result = new ArrayList<>();
        for (RequestComment c : comments) {
            if (c.getRequestId() != null && c.getRequestId().equals(requestId)) {
                result.add(c);
            }
        }
        return result;
    }

    public List<RequestComment> findCommentsByAuthor(long authorId) throws AppException {
        log.debug("AbstractRequestCommentDao.findCommentsByAuthor: поиск комментариев автора ID=" + authorId);
        List<RequestComment> result = new ArrayList<>();
        for (RequestComment c : comments) {
            if (c.getAuthorId() != null && c.getAuthorId().equals(authorId)) {
                result.add(c);
            }
        }
        return result;
    }

    public void updateRequestComment(RequestComment comment) throws AppException {
        log.debug("AbstractRequestCommentDao.updateRequestComment: обновление комментария ID=" + comment.getId());
        for (int i = 0; i < comments.size(); i++) {
            if (comments.get(i).getId() != null && comments.get(i).getId().equals(comment.getId())) {
                comments.set(i, comment);
                log.info("AbstractRequestCommentDao.updateRequestComment: комментарий обновлен");
                return;
            }
        }
        throw new AppException("Комментарий с ID=" + comment.getId() + " не найден для обновления");
    }

    public void deleteRequestComment(long id) throws AppException {
        log.debug("AbstractRequestCommentDao.deleteRequestComment: удаление комментария ID=" + id);
        for (int i = 0; i < comments.size(); i++) {
            if (comments.get(i).getId() != null && comments.get(i).getId().equals(id)) {
                comments.remove(i);
                log.info("AbstractRequestCommentDao.deleteRequestComment: комментарий удален");
                return;
            }
        }
        throw new AppException("Комментарий с ID=" + id + " не найден для удаления");
    }

    private DataProvider<RequestComment> dataProvider;
    public void setDataProvider(DataProvider<RequestComment> provider) { this.dataProvider = provider; }
    public void saveToStorage() throws AppException {
        if (dataProvider == null) throw new AppException("Провайдер не установлен");
        dataProvider.saveAll(this.comments);
    }
    public void loadFromStorage() throws AppException {
        if (dataProvider == null) throw new AppException("Провайдер не установлен");
        List<RequestComment> loaded = dataProvider.loadAll();
        this.comments.clear(); this.comments.addAll(loaded);
        if (!this.comments.isEmpty()) {
            long maxId = 0;
            for (RequestComment c : this.comments) { if (c.getId() != null && c.getId() > maxId) maxId = c.getId(); }
            this.nextId = maxId + 1;
        }
    }
    public RequestComment loadFromStorageById(long id) throws AppException {
        if (dataProvider == null) throw new AppException("Провайдер не установлен");
        return dataProvider.loadById(id);
    }
    public void updateInStorage(RequestComment entity) throws AppException {
        if (dataProvider == null) throw new AppException("Провайдер не установлен");
        dataProvider.update(entity);
    }
    public void deleteFromStorage(long id) throws AppException {
        if (dataProvider == null) throw new AppException("Провайдер не установлен");
        dataProvider.deleteById(id);
    }
}