package capstone.dhop.site.controller;

import capstone.dhop.site.dto.response.area.AreaResponse;
import capstone.dhop.site.exception.ApplicationException;
import capstone.dhop.site.exception.ErrorConstant;
import capstone.dhop.site.service.interfaces.AreaService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AreaController.class)
@DisplayName("Area Controller Unit Test")
class AreaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AreaService areaService;

    @Test
    @WithMockUser(username = "testUser")
    @DisplayName("GET /areas - Should return list of areas with status 200")
    void getAllAreas_Success() throws Exception {
        AreaResponse area1 = new AreaResponse();
        area1.setId(1L);
        area1.setCity("Ho Chi Minh");
        area1.setWard("Quan 1");

        AreaResponse area2 = new AreaResponse();
        area2.setId(2L);
        area2.setCity("Ha Noi");
        area2.setWard("Ba Dinh");

        when(areaService.getAreas()).thenReturn(List.of(area1, area2));

        mockMvc.perform(get("/areas")
                        .contentType(MediaType.APPLICATION_JSON))

                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id", is(1)))
                .andExpect(jsonPath("$[0].city", is("Ho Chi Minh")))
                .andExpect(jsonPath("$[1].city", is("Ha Noi")));
    }

    @Test
    @WithMockUser(username = "testUser")
    @DisplayName("GET /areas/{id} - Should return area detail with status 200")
    void getAreaById_Success() throws Exception {
        Long areaId = 99L;
        AreaResponse area = new AreaResponse();
        area.setId(areaId);
        area.setCity("Da Nang");
        area.setWard("Hai Chau");

        when(areaService.getAreaById(areaId)).thenReturn(area);

        mockMvc.perform(get("/areas/{id}", areaId)
                        .contentType(MediaType.APPLICATION_JSON))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(99)))
                .andExpect(jsonPath("$.city", is("Da Nang")))
                .andExpect(jsonPath("$.ward", is("Hai Chau")));
    }


    @Test
    @WithMockUser(username = "testUser")
    @DisplayName("GET /areas/{id} - Should return 404 when not found")
    void getAreaById_NotFound() throws Exception {

        Long areaId = 999L;

        when(areaService.getAreaById(areaId))
                .thenThrow(new ApplicationException(ErrorConstant.AREA_NOT_FOUND));

        // --- ACT & ASSERT ---
        mockMvc.perform(get("/areas/{id}", areaId)
                        .contentType(MediaType.APPLICATION_JSON))

                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Không tìm thấy khu vực"))
                .andExpect(jsonPath("$.code").value(404));

    }
}
