package com.adamkaz7.info.mapper;

import com.adamkaz7.info.dto.WikipediaDTO;
import com.adamkaz7.info.dto.WikipediaResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface WikipediaMapper {
    @Mapping(source = "thumbnail.source", target = "imageUrl")
    @Mapping(source = "contentUrls.desktop.page", target = "pageUrl")
    WikipediaDTO toDto(WikipediaResponseDTO response);
}
