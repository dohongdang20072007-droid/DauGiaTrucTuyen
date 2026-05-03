package service;

import com.fasterxml.jackson.databind.ObjectMapper;
import model.AuctionModel;
import util.JsonUtil;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AuctionService {

    private final ApiClient api = ApiClient.getInstance();
    private final ObjectMapper mapper = new ObjectMapper();

    public List<AuctionModel> getAllAuctions() throws Exception {
        String resp = api.get("/auctions");
        return JsonUtil.fromJsonList(resp, AuctionModel.class);
    }

    public List<AuctionModel> getAuctionsBySeller(String sellerId) throws Exception {
        String resp = api.get("/auctions?sellerId=" + sellerId);
        return JsonUtil.fromJsonList(resp, AuctionModel.class);
    }

    public AuctionModel getAuctionById(String id) throws Exception {
        String resp = api.get("/auctions/" + id);
        return JsonUtil.fromJson(resp, AuctionModel.class);
    }

    public void createAuction(String itemName,
                              String description,
                              double startPrice,
                              String itemType,
                              LocalDateTime start,
                              LocalDateTime end,
                              String sellerId) throws Exception {
        createAuction(
                itemName,
                description,
                startPrice,
                itemType,
                start,
                end,
                sellerId,
                ""
        );
    }

    public void createAuction(String itemName,
                              String description,
                              double startPrice,
                              String itemType,
                              LocalDateTime start,
                              LocalDateTime end,
                              String sellerId,
                              String imageUrl) throws Exception {
        Map<String, Object> bodyMap = new LinkedHashMap<>();
        bodyMap.put("itemName", itemName);
        bodyMap.put("description", description);
        bodyMap.put("startPrice", startPrice);
        bodyMap.put("startingPrice", startPrice);
        bodyMap.put("itemType", itemType);
        bodyMap.put("startTime", start.toString());
        bodyMap.put("endTime", end.toString());
        bodyMap.put("sellerId", sellerId);

        if (imageUrl != null && !imageUrl.isBlank()) {
            bodyMap.put("imageUrl", imageUrl);
            bodyMap.put("image_url", imageUrl);
        }

        String body = mapper.writeValueAsString(bodyMap);
        api.post("/auctions", body);
    }

    public void updateAuction(String id,
                              String itemName,
                              String description,
                              double startPrice,
                              LocalDateTime start,
                              LocalDateTime end) throws Exception {
        Map<String, Object> bodyMap = Map.of(
                "itemName", itemName,
                "description", description,
                "startPrice", startPrice,
                "startTime", start.toString(),
                "endTime", end.toString()
        );

        api.put("/auctions/" + id, mapper.writeValueAsString(bodyMap));
    }

    public void deleteAuction(String id) throws Exception {
        api.delete("/auctions/" + id);
    }

    public void cancelAuction(String id) throws Exception {
        api.post("/auctions/" + id + "/cancel", "{}");
    }
}