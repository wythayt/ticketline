package ticketline.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ticketline.domain.model.News;

import java.util.List;

/**
 * Repository for News entities.
 */
public interface NewsRepository extends JpaRepository<News, Long> {

    /**
     * Public list: returns all news ordered by publication date.
     */
    List<News> findAllByOrderByPublicationDateDesc();

    /**
     * Returns unread news for the given user.
     * @param email user email
     * @return list of unread news
     */
    @Query("""
        select n from News n
        where not exists (
            select 1 from NewsUserStatus s
            where s.newsId = n.id
              and s.userEmail = :email
        )
        order by n.publicationDate desc
        """)
    List<News> findUnreadForUser(@Param("email") String email);

    /**
     * Returns read (past) news for the given user.
     * @param email user email
     * @return list of read news
     */
    @Query("""
        select n from News n
        where exists (
            select 1 from NewsUserStatus s
            where s.newsId = n.id
              and s.userEmail = :email
        )
        order by n.publicationDate desc
        """)
    List<News> findReadForUser(@Param("email") String email);
}
