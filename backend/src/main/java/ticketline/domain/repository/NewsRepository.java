package ticketline.domain.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ticketline.domain.model.News;

/**
 * Repository for News entities.
 */
public interface NewsRepository extends JpaRepository<News, Long> {

    /**
     * Public list: returns page of news ordered by publication date.
     *
     * @param pageable pagination and sorting information
     * @return page of news sorted by publication date in descending order
     */
    Page<News> findAllByOrderByPublicationDateDesc(Pageable pageable);

    /**
     * Returns unread news for the given user as a page.
     * <p>
     * Unread means there is no entry in NewsUserStatus for (newsId, userEmail).
     *
     * @param email user email
     * @param pageable pagination and sorting information
     * @return page of unread news
     */
    @Query("""
        select n from News n
        where not exists (
            select 1 from NewsUserStatus s
            where s.newsId = n.id
              and s.userEmail = :email
        )
        """)
    Page<News> findUnreadForUser(@Param("email") String email, Pageable pageable);

    /**
     * Returns read (past) news for the given user as a page.
     * <p>
     * Read means there is an entry in NewsUserStatus for (newsId, userEmail).
     *
     * @param email user email
     * @param pageable pagination and sorting information
     * @return page of read news
     */
    @Query("""
        select n from News n
        where exists (
            select 1 from NewsUserStatus s
            where s.newsId = n.id
              and s.userEmail = :email
        )
        """)
    Page<News> findReadForUser(@Param("email") String email, Pageable pageable);
}
