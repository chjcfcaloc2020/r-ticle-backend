package com.r_ticle.service;

import com.r_ticle.dto.TagDTO;
import com.r_ticle.entity.Tag;
import com.r_ticle.exception.ResourceAlreadyExistsException;
import com.r_ticle.exception.ResourceNotFoundException;
import com.r_ticle.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TagService {
    private final TagRepository tagRepository;

    public Tag createTag(TagDTO tagDTO) {
        if (tagRepository.existsByName(tagDTO.getName())) {
            throw new ResourceAlreadyExistsException("Tag name already exists");
        }
        Tag newTag = new Tag();
        newTag.setName(tagDTO.getName());
        newTag.setSlug(tagDTO.getSlug());
        return tagRepository.save(newTag);
    }

    public List<Tag> getAllTags() {
        return tagRepository.findAll();
    }

    public Tag getTagById(Long id) {
        return tagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag with ID = " + id + " not found"));
    }

    public Tag updateTag(Long id, TagDTO tagDTO) {
        Tag tag = getTagById(id);
        tag.setName(tagDTO.getName());
        tag.setSlug(tagDTO.getSlug());
        return tagRepository.save(tag);
    }

    public void deleteTag(Long id) {
        Tag tag = getTagById(id);
        tagRepository.delete(tag);
    }
}
