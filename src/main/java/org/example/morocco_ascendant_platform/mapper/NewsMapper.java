package org.example.morocco_ascendant_platform.mapper;


import org.example.morocco_ascendant_platform.dto.NewsDto;
import org.example.morocco_ascendant_platform.model.News;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring" ,unmappedSourcePolicy = ReportingPolicy.IGNORE)

public interface NewsMapper {

    NewsDto toNewsDto(News news);

    News toNewsEntity(NewsDto newsDto);
}
