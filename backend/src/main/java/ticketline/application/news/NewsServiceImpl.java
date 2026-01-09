package ticketline.application.news;

import org.springframework.stereotype.Service;
import ticketline.api.dto.news.CreateNewsRequest;
import ticketline.api.dto.news.NewsDetailDto;
import ticketline.api.dto.news.NewsSummaryDto;
import ticketline.application.news.NewsService;

import java.util.Collections;
import java.util.List;

/**
 * Implementation of NewsService with placeholder data and no DB integration yet.
 */
@Service
public class NewsServiceImpl implements NewsService {

    @Override
    public List<NewsSummaryDto> findUnreadByUser(String userEmail) {
        // TODO: implement DB retrieval in a later story
        return Collections.emptyList();
    }

    @Override
    public List<NewsSummaryDto> findReadByUser(String userEmail) {
        // TODO: implement DB retrieval in a later story
        return Collections.emptyList();
    }

    @Override
    public NewsDetailDto findDetail(Long newsId, String userEmail) {
        // TODO: implement DB retrieval in a later story
        return null;
    }

    @Override
    public Long create(CreateNewsRequest request) {
        // TODO: persist in DB in a later story
        return 1L; // placeholder id
    }
}
