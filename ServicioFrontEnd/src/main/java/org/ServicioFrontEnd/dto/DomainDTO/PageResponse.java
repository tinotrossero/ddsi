package org.ServicioFrontEnd.dto.DomainDTO;

import lombok.Data;
import lombok.Getter;

import java.util.List;

@Data
public class PageResponse<HechoDTO> {
    private List<HechoDTO> content; // Los hechos que va a mostrar

    private Integer page; // la página a la que pertenecen esos hechos
    private Integer size; // el tamaño de la página o cuantos hechos entran ahí
    private Long totalElements; // cantidad total de elementos en todas las páginas
    private Integer totalPages; // cantidad total de páginas

    public PageResponse(List<HechoDTO> content, Integer page, Integer size, Long totalElements) {
        this.content = content;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = (int) Math.ceil((double) totalElements / size);
    }


    public Integer getNumber() { return page; }
    public boolean isHasPrevious() { return page > 0; }
    public boolean isHasNext() { return page + 1 < totalPages; }

}