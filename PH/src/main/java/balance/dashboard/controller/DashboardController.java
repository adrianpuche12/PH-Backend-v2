package balance.dashboard.controller;

import balance.dashboard.dto.DashboardDTO;
import balance.dashboard.service.DashboardService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v2/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    /**
     * Resumen del sistema.
     * - Admin sin restricciones → todos los locales.
     * - Usuario con accessibleStoreIds (SOCIO, etc.) → solo sus locales,
     *   ignorando cualquier storeIds que el cliente envíe.
     */
    @GetMapping
    @SuppressWarnings("unchecked")
    public ResponseEntity<DashboardDTO> getDashboard(
            @RequestParam(required = false) List<Long> storeIds,
            HttpServletRequest request) {

        List<Long> accessibleStoreIds = (List<Long>) request.getAttribute("accessibleStoreIds");
        List<Long> effectiveStoreIds = (accessibleStoreIds != null && !accessibleStoreIds.isEmpty())
                ? accessibleStoreIds   // server-side enforcement: ignore client storeIds
                : storeIds;            // admin: usa lo que manda el cliente (o null = todos)

        return ResponseEntity.ok(dashboardService.getDashboard(effectiveStoreIds));
    }
}

