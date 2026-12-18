package org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.controllers;

import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.dtos.ProvinceCreateDTO;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.dtos.ProvinceDTO;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.dtos.ProvinceDetailDTO;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.dtos.ProvinceUpdateDTO;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.dtos.RegionDTO;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.exceptions.DuplicateResourceException;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.exceptions.ResourceNotFoundException;
import org.iesalixar.daw2.rafaelvegalibrero.ticketlogger.services.ProvinceService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProvinceControllerTest {

    private static final Locale SPANISH = Locale.of("es");
    private static final Long PROVINCE_ID = 1L;
    private static final Long MISSING_ID = 99L;
    private static final String LIST_VIEW = "views/province/province-list";
    private static final String FORM_VIEW = "views/province/province-form";
    private static final String DETAIL_VIEW = "views/province/province-detail";
    private static final String LIST_REDIRECT = "redirect:/provinces";
    private static final String NOT_FOUND_MESSAGE = "Provincia no encontrada";
    private static final String DETAIL_NOT_FOUND_KEY = "msg.province-controller.detail.notFound";
    private static final Pageable DEFAULT_PAGEABLE = PageRequest.of(0, 10, Sort.by("name"));

    @Mock
    private ProvinceService provinceService;

    @Mock
    private MessageSource messageSource;

    @InjectMocks
    private ProvinceController controller;

    private final Model model = new ExtendedModelMap();
    private final RedirectAttributes redirectAttributes = new RedirectAttributesModelMap();
    private final RegionDTO region = new RegionDTO(1L, "01", "Andalucía");
    private final List<RegionDTO> regions = List.of(region);
    private final ProvinceCreateDTO newProvince = new ProvinceCreateDTO(null, "41", "Sevilla", 1L);
    private final ProvinceUpdateDTO editedProvince = new ProvinceUpdateDTO(PROVINCE_ID, "41", "Sevilla", 1L);

    @ParameterizedTest(name = "{0} produce sortParam={1}")
    @MethodSource("listSorts")
    @DisplayName("El listado entrega la página y el orden a la vista")
    void listProvincesReturnsPageAndSort(Pageable pageable, String expectedSort) {
        Page<ProvinceDTO> page = new PageImpl<>(List.of(new ProvinceDTO(1L, "41", "Sevilla", "Andalucía"),
                new ProvinceDTO(2L, "11", "Cádiz", "Andalucía")), pageable, 2);
        when(provinceService.list(pageable)).thenReturn(page);

        assertEquals(LIST_VIEW, controller.listProvinces(pageable, model, SPANISH));
        assertSame(page, model.getAttribute("page"));
        assertEquals(expectedSort, model.getAttribute("sortParam"));
        verify(provinceService).list(pageable);
    }

    private static Stream<Arguments> listSorts() {
        return Stream.of(
                Arguments.of(DEFAULT_PAGEABLE, "name,asc"),
                Arguments.of(PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "code")), "code,desc"),
                Arguments.of(PageRequest.of(0, 10), "name,asc"));
    }

    @Test
    @DisplayName("Si falla el listado, la vista recibe el mensaje traducido")
    void listProvincesShowsError() {
        when(provinceService.list(DEFAULT_PAGEABLE)).thenThrow(new IllegalStateException());
        when(messageSource.getMessage("msg.province-controller.list.error", null, SPANISH))
                .thenReturn("Error al listar provincias");

        assertEquals(LIST_VIEW, controller.listProvinces(DEFAULT_PAGEABLE, model, SPANISH));
        assertEquals("Error al listar provincias", model.getAttribute("errorMessage"));
        assertFalse(model.containsAttribute("page"));
        verify(messageSource).getMessage("msg.province-controller.list.error", null, SPANISH);
    }

    @Test
    @DisplayName("El formulario de alta recibe una provincia vacía y las regiones")
    void showNewFormReturnsEmptyProvinceAndRegions() {
        when(provinceService.listRegionsForSelect()).thenReturn(regions);

        assertEquals(FORM_VIEW, controller.showNewForm(model, SPANISH));
        ProvinceCreateDTO province = assertInstanceOf(ProvinceCreateDTO.class, model.getAttribute("province"));
        assertNull(province.getId());
        assertNull(province.getCode());
        assertNull(province.getName());
        assertNull(province.getRegionId());
        assertEquals(regions, model.getAttribute("listRegions"));
        verify(provinceService).listRegionsForSelect();
    }

    @Test
    @DisplayName("Si falla la carga de regiones, el formulario de alta muestra el error")
    void showNewFormShowsRegionLoadError() {
        when(provinceService.listRegionsForSelect()).thenThrow(new IllegalStateException());
        when(messageSource.getMessage("msg.province-controller.edit.error", null, SPANISH))
                .thenReturn("Error al cargar las regiones");

        assertEquals(FORM_VIEW, controller.showNewForm(model, SPANISH));
        assertEquals("Error al cargar las regiones", model.getAttribute("errorMessage"));
    }

    @Test
    @DisplayName("El formulario de edición recibe la provincia y las regiones")
    void showEditFormReturnsProvinceAndRegions() {
        when(provinceService.getForEdit(PROVINCE_ID)).thenReturn(editedProvince);
        when(provinceService.listRegionsForSelect()).thenReturn(regions);

        assertEquals(FORM_VIEW, controller.showEditForm(PROVINCE_ID, model, redirectAttributes, SPANISH));
        assertSame(editedProvince, model.getAttribute("province"));
        assertEquals(regions, model.getAttribute("listRegions"));
        verify(provinceService).getForEdit(PROVINCE_ID);
        verify(provinceService).listRegionsForSelect();
    }

    @Test
    @DisplayName("Editar una provincia inexistente redirige al listado con un aviso")
    void showEditFormRedirectsWhenProvinceIsMissing() {
        when(provinceService.getForEdit(MISSING_ID)).thenThrow(notFound());
        when(messageSource.getMessage("msg.province-controller.edit.notfound", null, SPANISH))
                .thenReturn(NOT_FOUND_MESSAGE);

        assertEquals(LIST_REDIRECT, controller.showEditForm(MISSING_ID, model, redirectAttributes, SPANISH));
        assertEquals(NOT_FOUND_MESSAGE, redirectAttributes.getFlashAttributes().get("errorMessage"));
        verify(provinceService, never()).listRegionsForSelect();
    }

    @Test
    @DisplayName("Si falla la carga de la edición, se vuelve al listado con un aviso")
    void showEditFormRedirectsOnError() {
        when(provinceService.getForEdit(PROVINCE_ID)).thenThrow(new IllegalStateException());
        when(messageSource.getMessage("msg.province-controller.edit.error", null, SPANISH))
                .thenReturn("Error al cargar la edición");

        assertEquals(LIST_REDIRECT, controller.showEditForm(PROVINCE_ID, model, redirectAttributes, SPANISH));
        assertEquals("Error al cargar la edición", redirectAttributes.getFlashAttributes().get("errorMessage"));
    }

    @Test
    @DisplayName("Un alta válida crea la provincia y vuelve al listado")
    void insertProvinceCreatesProvinceAndRedirects() {
        BindingResult validation = new BeanPropertyBindingResult(newProvince, "province");

        assertEquals(LIST_REDIRECT, controller.insertProvince(newProvince, validation, redirectAttributes, model, SPANISH));
        verify(provinceService).create(newProvince);
        assertTrue(redirectAttributes.getFlashAttributes().isEmpty());
    }

    @Test
    @DisplayName("Un alta con errores recarga las regiones sin crear la provincia")
    void insertProvinceReloadsFormOnValidationErrors() {
        ProvinceCreateDTO invalidProvince = new ProvinceCreateDTO(null, "", "Sevilla", 1L);
        BindingResult validation = new BeanPropertyBindingResult(invalidProvince, "province");
        validation.rejectValue("code", "msg.province.code.notEmpty");
        when(provinceService.listRegionsForSelect()).thenReturn(regions);

        assertEquals(FORM_VIEW,
                controller.insertProvince(invalidProvince, validation, redirectAttributes, model, SPANISH));
        assertEquals(regions, model.getAttribute("listRegions"));
        verify(provinceService).listRegionsForSelect();
        verify(provinceService, never()).create(any());
    }

    @Test
    @DisplayName("Un código duplicado redirige al alta con un aviso")
    void insertProvinceRedirectsOnDuplicate() {
        BindingResult validation = new BeanPropertyBindingResult(newProvince, "province");
        doThrow(new DuplicateResourceException("Province", "code", "41")).when(provinceService).create(newProvince);
        when(messageSource.getMessage("msg.province-controller.insert.codeExist", null, SPANISH))
                .thenReturn("El código ya existe");

        assertEquals("redirect:/provinces/new",
                controller.insertProvince(newProvince, validation, redirectAttributes, model, SPANISH));
        assertEquals("El código ya existe", redirectAttributes.getFlashAttributes().get("errorMessage"));
    }

    @Test
    @DisplayName("Un fallo de alta redirige al formulario con el mensaje traducido")
    void insertProvinceRedirectsOnError() {
        BindingResult validation = new BeanPropertyBindingResult(newProvince, "province");
        doThrow(IllegalStateException.class).when(provinceService).create(newProvince);
        when(messageSource.getMessage("msg.province-controller.insert.error", null, SPANISH))
                .thenReturn("Error al crear la provincia");

        assertEquals("redirect:/provinces/new",
                controller.insertProvince(newProvince, validation, redirectAttributes, model, SPANISH));
        assertEquals("Error al crear la provincia", redirectAttributes.getFlashAttributes().get("errorMessage"));
    }

    @Test
    @DisplayName("Una edición válida actualiza la provincia y vuelve al listado")
    void updateProvinceUpdatesProvinceAndRedirects() {
        BindingResult validation = new BeanPropertyBindingResult(editedProvince, "province");

        assertEquals(LIST_REDIRECT,
                controller.updateProvince(editedProvince, validation, redirectAttributes, model, SPANISH));
        verify(provinceService).update(editedProvince);
        assertTrue(redirectAttributes.getFlashAttributes().isEmpty());
    }

    @Test
    @DisplayName("Una edición con errores recarga las regiones sin actualizar la provincia")
    void updateProvinceReloadsFormOnValidationErrors() {
        ProvinceUpdateDTO invalidProvince = new ProvinceUpdateDTO(PROVINCE_ID, "41", "", 1L);
        BindingResult validation = new BeanPropertyBindingResult(invalidProvince, "province");
        validation.rejectValue("name", "msg.province.name.notEmpty");
        when(provinceService.listRegionsForSelect()).thenReturn(regions);

        assertEquals(FORM_VIEW,
                controller.updateProvince(invalidProvince, validation, redirectAttributes, model, SPANISH));
        assertEquals(regions, model.getAttribute("listRegions"));
        verify(provinceService).listRegionsForSelect();
        verify(provinceService, never()).update(any());
    }

    @Test
    @DisplayName("Un duplicado en la edición redirige al formulario de esa provincia")
    void updateProvinceRedirectsOnDuplicate() {
        BindingResult validation = new BeanPropertyBindingResult(editedProvince, "province");
        doThrow(new DuplicateResourceException("Province", "code", "41")).when(provinceService).update(editedProvince);
        when(messageSource.getMessage("msg.province-controller.update.codeExist", null, SPANISH))
                .thenReturn("El código pertenece a otra provincia");

        assertEquals("redirect:/provinces/edit?id=1",
                controller.updateProvince(editedProvince, validation, redirectAttributes, model, SPANISH));
        assertEquals("El código pertenece a otra provincia", redirectAttributes.getFlashAttributes().get("errorMessage"));
    }

    @Test
    @DisplayName("Actualizar una provincia inexistente redirige al listado con un aviso")
    void updateProvinceRedirectsWhenProvinceIsMissing() {
        ProvinceUpdateDTO missingProvince = new ProvinceUpdateDTO(MISSING_ID, "41", "Sevilla", 1L);
        BindingResult validation = new BeanPropertyBindingResult(missingProvince, "province");
        doThrow(notFound()).when(provinceService).update(missingProvince);
        when(messageSource.getMessage(DETAIL_NOT_FOUND_KEY, null, SPANISH)).thenReturn(NOT_FOUND_MESSAGE);

        assertEquals(LIST_REDIRECT,
                controller.updateProvince(missingProvince, validation, redirectAttributes, model, SPANISH));
        assertEquals(NOT_FOUND_MESSAGE, redirectAttributes.getFlashAttributes().get("errorMessage"));
    }

    @Test
    @DisplayName("Un fallo de actualización redirige al formulario de edición con un aviso")
    void updateProvinceRedirectsOnError() {
        BindingResult validation = new BeanPropertyBindingResult(editedProvince, "province");
        doThrow(IllegalStateException.class).when(provinceService).update(editedProvince);
        when(messageSource.getMessage("msg.province-controller.update.error", null, SPANISH))
                .thenReturn("Error al actualizar la provincia");

        assertEquals("redirect:/provinces/edit?id=1",
                controller.updateProvince(editedProvince, validation, redirectAttributes, model, SPANISH));
        assertEquals("Error al actualizar la provincia", redirectAttributes.getFlashAttributes().get("errorMessage"));
    }

    @Test
    @DisplayName("El borrado elimina la provincia indicada y vuelve al listado")
    void deleteProvinceDeletesProvinceAndRedirects() {
        assertEquals(LIST_REDIRECT, controller.deleteProvince(PROVINCE_ID, redirectAttributes, SPANISH));
        verify(provinceService).delete(PROVINCE_ID);
        assertTrue(redirectAttributes.getFlashAttributes().isEmpty());
    }

    @Test
    @DisplayName("Borrar una provincia inexistente redirige al listado con un aviso")
    void deleteProvinceRedirectsWhenProvinceIsMissing() {
        doThrow(notFound()).when(provinceService).delete(MISSING_ID);
        when(messageSource.getMessage(DETAIL_NOT_FOUND_KEY, null, SPANISH)).thenReturn(NOT_FOUND_MESSAGE);

        assertEquals(LIST_REDIRECT, controller.deleteProvince(MISSING_ID, redirectAttributes, SPANISH));
        assertEquals(NOT_FOUND_MESSAGE, redirectAttributes.getFlashAttributes().get("errorMessage"));
        verify(provinceService).delete(MISSING_ID);
    }

    @Test
    @DisplayName("Un fallo de borrado redirige al listado con el mensaje traducido")
    void deleteProvinceRedirectsOnError() {
        doThrow(IllegalStateException.class).when(provinceService).delete(PROVINCE_ID);
        when(messageSource.getMessage("msg.province-controller.delete.error", null, SPANISH))
                .thenReturn("Error al borrar la provincia");

        assertEquals(LIST_REDIRECT, controller.deleteProvince(PROVINCE_ID, redirectAttributes, SPANISH));
        assertEquals("Error al borrar la provincia", redirectAttributes.getFlashAttributes().get("errorMessage"));
    }

    @Test
    @DisplayName("La vista de detalle recibe la provincia y su región")
    void showDetailReturnsProvince() {
        ProvinceDetailDTO detail = new ProvinceDetailDTO(PROVINCE_ID, "41", "Sevilla", region);
        when(provinceService.getDetail(PROVINCE_ID)).thenReturn(detail);

        assertEquals(DETAIL_VIEW, controller.showDetail(PROVINCE_ID, model, redirectAttributes, SPANISH));
        assertSame(detail, model.getAttribute("province"));
        verify(provinceService).getDetail(PROVINCE_ID);
    }

    @Test
    @DisplayName("Consultar una provincia inexistente redirige al listado con un aviso")
    void showDetailRedirectsWhenProvinceIsMissing() {
        when(provinceService.getDetail(MISSING_ID)).thenThrow(notFound());
        when(messageSource.getMessage(DETAIL_NOT_FOUND_KEY, null, SPANISH)).thenReturn(NOT_FOUND_MESSAGE);

        assertEquals(LIST_REDIRECT, controller.showDetail(MISSING_ID, model, redirectAttributes, SPANISH));
        assertEquals(NOT_FOUND_MESSAGE, redirectAttributes.getFlashAttributes().get("errorMessage"));
    }

    @Test
    @DisplayName("Un fallo de consulta redirige al listado con el mensaje traducido")
    void showDetailRedirectsOnError() {
        when(provinceService.getDetail(PROVINCE_ID)).thenThrow(new IllegalStateException());
        when(messageSource.getMessage("msg.province-controller.detail.error", null, SPANISH))
                .thenReturn("Error al consultar la provincia");

        assertEquals(LIST_REDIRECT, controller.showDetail(PROVINCE_ID, model, redirectAttributes, SPANISH));
        assertEquals("Error al consultar la provincia", redirectAttributes.getFlashAttributes().get("errorMessage"));
    }

    private ResourceNotFoundException notFound() {
        return new ResourceNotFoundException("Province", "id", MISSING_ID);
    }
}
