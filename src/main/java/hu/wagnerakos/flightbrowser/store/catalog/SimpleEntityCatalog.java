package hu.wagnerakos.flightbrowser.store.catalog;

import hu.wagnerakos.flightbrowser.dto.EntityDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record SimpleEntityCatalog<T extends EntityDto>(
        Map<String, T> itemsById
) {

    public SimpleEntityCatalog() {
        this(new LinkedHashMap<>());
    }

    public void appendItem(T item) {
        itemsById.put(item.id(), item);
    }

    public Page<T> getPage(Pageable pageable) {
        List<T> slice = this.itemsById.values()
                .stream()
                .skip(pageable.getOffset())
                .limit(pageable.getPageSize())
                .toList();

        return new PageImpl<>(slice, pageable, this.itemsById.size());
    }

    public List<T> getAll() {
        return List.copyOf(itemsById.values());
    }
}
