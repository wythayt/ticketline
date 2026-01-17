package ticketline.infrastructure.datagenerator;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import ticketline.domain.model.Merch;
import ticketline.domain.repository.MerchRepository;
import ticketline.infrastructure.Types.PriceType;

import java.util.ArrayList;
import java.util.List;

@Order(4)
@Component
@ConditionalOnProperty(name = "fake-data.enabled", havingValue = "true", matchIfMissing = true)
public class FakeMerchGenerator implements CommandLineRunner {

    private final MerchRepository merchRepository;

    public FakeMerchGenerator(MerchRepository merchRepository) {
        this.merchRepository = merchRepository;
    }

    @Override
    public void run(String... args) {
        merchRepository.deleteAll();

        List<Merch> merchItems = new ArrayList<>();
        String[] images = {"/media/merch1.png", "/media/merch2.png", "/media/merch3.jpg", "/media/merch4.jpg", "/media/merch5.jpg", "/media/merch6.jpg"};

        merchItems.add(buildMerch("Canvas Tote", "Durable cotton tote with event logo.", 12.99, 120, images[3], PriceType.MONEY));
        merchItems.add(buildMerch("Sticker Pack", "Set of 8 glossy vinyl stickers.", 4.50, 300, images[4], PriceType.MONEY));
        merchItems.add(buildMerch("Enamel Pin", "Limited edition enamel pin.", 7.25, 180, images[5], PriceType.MONEY));
        merchItems.add(buildMerch("Poster A2", "High-quality art print poster.", 9.90, 90, images[4], PriceType.MONEY));
        merchItems.add(buildMerch("Lanyard", "Woven lanyard with metal clasp.", 3.75, 250, images[0], PriceType.MONEY));

        merchItems.add(buildMerch("VIP Badge", "Collectible badge for loyal fans.", 250, 50, images[1], PriceType.REWORDS));
        merchItems.add(buildMerch("Backstage Pass", "Redeem for backstage access.", 600, 20, images[0], PriceType.REWORDS));
        merchItems.add(buildMerch("Signed Card", "Artist-signed collectible card.", 180, 75, images[1], PriceType.REWORDS));
        merchItems.add(buildMerch("Meet & Greet", "Short meet & greet experience.", 900, 10, images[0], PriceType.REWORDS));
        merchItems.add(buildMerch("Priority Entry", "Skip-the-line entry voucher.", 320, 40, images[1], PriceType.REWORDS));

        merchRepository.saveAll(merchItems);
    }

    private Merch buildMerch(String title, String description, double price, int quantity, String imageId, PriceType priceType) {
        Merch merch = new Merch();
        merch.setTitle(title);
        merch.setDescription(description);
        merch.setPrice(price);
        merch.setQuantity(quantity);
        merch.setImageId(imageId);
        merch.setPriceType(priceType);
        return merch;
    }
}
