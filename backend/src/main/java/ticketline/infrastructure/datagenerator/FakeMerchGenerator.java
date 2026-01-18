package ticketline.infrastructure.datagenerator;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import ticketline.domain.model.Merch;
import ticketline.domain.repository.CartItemRepository;
import ticketline.domain.repository.MerchRepository;
import ticketline.infrastructure.Types.PriceType;

import java.util.ArrayList;
import java.util.List;

@Order(4)
@Component
@ConditionalOnProperty(name = "fake-data.enabled", havingValue = "true", matchIfMissing = true)
public class FakeMerchGenerator implements CommandLineRunner {

    private final MerchRepository merchRepository;
    private final CartItemRepository cartItemRepository;

    public FakeMerchGenerator(MerchRepository merchRepository, CartItemRepository cartItemRepository) {
        this.merchRepository = merchRepository;
        this.cartItemRepository = cartItemRepository;
    }

    @Override
    public void run(String... args) {
        if (merchRepository.count() == 0) {
            cartItemRepository.deleteAll();
            merchRepository.deleteAll();

            List<Merch> merchItems = new ArrayList<>();
            String[] images = {
                "/media/merch3.jpg",
                "/media/merch4.jpg",
                "/media/merch5.jpg",
                "/media/merch6.jpg"
            };

            merchItems.add(buildMerch("Canvas Tote Reward", "Durable cotton tote with event logo.", 1200, 80, images[0], PriceType.POINTS));
            merchItems.add(buildMerch("Sticker Pack Reward", "Set of 8 glossy vinyl stickers.", 450, 200, images[1], PriceType.POINTS));
            merchItems.add(buildMerch("Enamel Pin Reward", "Limited edition enamel pin.", 725, 140, images[2], PriceType.POINTS));

            merchItems.add(buildMerch("Canvas Tote", "Durable cotton tote with event logo.", 12.99, 120, images[3], PriceType.MONEY));
            merchItems.add(buildMerch("Sticker Pack", "Set of 8 glossy vinyl stickers.", 4.50, 300, images[0], PriceType.MONEY));
            merchItems.add(buildMerch("Enamel Pin", "Limited edition enamel pin.", 7.25, 180, images[1], PriceType.MONEY));
            merchItems.add(buildMerch("Sticker Pack", "Set of 8 glossy vinyl stickers.", 4.50, 300, images[2], PriceType.MONEY));
            merchItems.add(buildMerch("Enamel Pin", "Limited edition enamel pin.", 7.25, 180, images[3], PriceType.MONEY));


            merchRepository.saveAll(merchItems);
        }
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
