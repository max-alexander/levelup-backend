package cl.duoc.levelup.service;

import cl.duoc.levelup.dto.CategoryDto;
import cl.duoc.levelup.exception.ApiException;
import cl.duoc.levelup.model.Category;
import cl.duoc.levelup.repository.CategoryRepository;
import cl.duoc.levelup.repository.GameRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categories;
    private final GameRepository games;

    public List<CategoryDto> findAll() {
        return categories.findAll().stream().map(CategoryDto::from).toList();
    }

    public CategoryDto findById(Long id) {
        return CategoryDto.from(get(id));
    }

    @Transactional
    public CategoryDto create(CategoryDto dto) {
        if (categories.existsByNameIgnoreCase(dto.name().trim())) throw ApiException.conflict("Ya existe una categoría con ese nombre.");
        Category saved = categories.save(Category.builder()
                .name(dto.name().trim()).description(dto.description()).icon(dto.icon() == null ? "fa-gamepad" : dto.icon()).build());
        return CategoryDto.from(saved);
    }

    @Transactional
    public CategoryDto update(Long id, CategoryDto dto) {
        Category category = get(id);
        categories.findByNameIgnoreCase(dto.name().trim())
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> { throw ApiException.conflict("Ya existe una categoría con ese nombre."); });
        category.setName(dto.name().trim());
        category.setDescription(dto.description());
        if (dto.icon() != null) category.setIcon(dto.icon());
        return CategoryDto.from(category);
    }

    @Transactional
    public void delete(Long id) {
        Category category = get(id);
        long inUse = games.countByCategoryId(id);
        if (inUse > 0) throw ApiException.conflict("No se puede eliminar: la categoría tiene " + inUse + " producto(s).");
        categories.delete(category);
    }

    Category get(Long id) {
        return categories.findById(id).orElseThrow(() -> ApiException.notFound("La categoría"));
    }
}
