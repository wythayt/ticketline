package ticketline.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ticketline.api.dto.MerchDto;
import ticketline.application.MerchService;

import java.util.List;

@RestController
@RequestMapping("/api/merch")
public class MerchEndpoint {
    private  final MerchService merchService;


    public MerchEndpoint(MerchService merchService) {
        this.merchService = merchService;
    }

    @GetMapping("/api/merch")
    public List<MerchDto> getAllMerch() {
        return merchService.getAllMerch();
    }
}
