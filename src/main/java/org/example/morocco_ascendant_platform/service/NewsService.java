package org.example.morocco_ascendant_platform.service;

import org.example.morocco_ascendant_platform.dto.NewsDto;
import org.example.morocco_ascendant_platform.mapper.NewsMapper;
import org.example.morocco_ascendant_platform.repository.NewsRepository;

import org.example.morocco_ascendant_platform.model.News;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class NewsService {
    private final NewsMapper newsMapper;
    private final NewsRepository newsRepository;

    public NewsService(NewsMapper newsMapper,NewsRepository newsRepository) {
        this.newsMapper = newsMapper;
        this.newsRepository = newsRepository;
    }

    public NewsDto saveNews(NewsDto newsDto){
        return newsMapper
                .toNewsDto(newsRepository
                  .save(newsMapper
                          .toNewsEntity(newsDto)));
    }

    public List<NewsDto> findAllNews()
    {
        return newsRepository
                .findAll()
                .stream()
                .map(news -> newsMapper.toNewsDto(news))
                .toList();
    }

    public NewsDto getNewsById(Long id) {
        News news = newsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("News not found with id: " + id));
        return newsMapper.toNewsDto(news);
    }

    public NewsDto updateNews(Long id, NewsDto newsDto) {
        News existingNews = newsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("News not found with id: " + id));

        existingNews.setTitle(newsDto.getTitle());
        existingNews.setContent(newsDto.getContent());
        existingNews.setCategory(newsDto.getCategory());
        existingNews.setAuthor(newsDto.getAuthor());

        News updatedNews = newsRepository.save(existingNews);
        return newsMapper.toNewsDto(updatedNews);
    }

    public void deleteNews(Long id) {

    }
}
