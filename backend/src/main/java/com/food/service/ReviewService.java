package com.food.service;

import com.food.dto.PageResult;
import com.food.dto.ReviewDTO;
import com.food.entity.Food;
import com.food.entity.FoodReview;
import com.food.entity.User;
import com.food.repository.FoodRepository;
import com.food.repository.FoodReviewRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 评价服务
 */
@Service
public class ReviewService {

    @Autowired
    private FoodReviewRepository reviewRepository;

    @Autowired
    private FoodRepository foodRepository;

    @Autowired
    private UserService userService;

    /**
     * 获取美食的评价列表
     */
    public PageResult<ReviewDTO> getReviewsByFoodId(Long foodId, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<FoodReview> reviewPage = reviewRepository.findByFoodIdAndStatusAndDeletedOrderByCreateTimeDesc(
                foodId, 1, 0, pageable);

        List<ReviewDTO> records = reviewPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return new PageResult<>(records, reviewPage.getTotalElements(), (long) page, (long) size);
    }

    /**
     * 获取美食的最新评价
     */
    public List<ReviewDTO> getLatestReviews(Long foodId) {
        List<FoodReview> reviews = reviewRepository.findTop5ByFoodIdAndStatusAndDeletedOrderByCreateTimeDesc(
                foodId, 1, 0);
        return reviews.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    /**
     * 获取用户的评价列表
     */
    public PageResult<ReviewDTO> getReviewsByUserId(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<FoodReview> reviewPage = reviewRepository.findByUserIdAndDeletedOrderByCreateTimeDesc(
                userId, 0, pageable);

        List<ReviewDTO> records = reviewPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return new PageResult<>(records, reviewPage.getTotalElements(), (long) page, (long) size);
    }

    /**
     * 创建评价
     */
    @Transactional
    public ReviewDTO createReview(ReviewDTO dto) {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("请先登录");
        }

        // 检查美食是否存在
        Food food = foodRepository.findById(dto.getFoodId())
                .orElseThrow(() -> new RuntimeException("美食不存在"));

        // 检查是否已经评价过
        if (reviewRepository.existsByUserIdAndFoodIdAndDeleted(currentUser.getId(), dto.getFoodId(), 0)) {
            throw new RuntimeException("您已经评价过该美食");
        }

        FoodReview review = new FoodReview();
        review.setFoodId(dto.getFoodId());
        review.setUserId(currentUser.getId());
        review.setRating(dto.getRating());
        review.setContent(dto.getContent());
        review.setImages(dto.getImages());
        review.setStatus(1);

        review = reviewRepository.save(review);

        // 更新美食的平均评分
        updateFoodAvgRating(dto.getFoodId());

        return convertToDTO(review);
    }

    /**
     * 删除评价
     */
    @Transactional
    public void deleteReview(Long id) {
        FoodReview review = reviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("评价不存在"));

        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("请先登录");
        }

        // 检查权限
        if (!review.getUserId().equals(currentUser.getId()) && !"ADMIN".equals(currentUser.getRole())) {
            throw new RuntimeException("没有权限删除");
        }

        Long foodId = review.getFoodId();
        review.setDeleted(1);
        reviewRepository.save(review);

        // 更新美食的平均评分
        updateFoodAvgRating(foodId);
    }

    /**
     * 更新美食的平均评分
     */
    private void updateFoodAvgRating(Long foodId) {
        BigDecimal avgRating = reviewRepository.calculateAvgRating(foodId);
        if (avgRating == null) {
            avgRating = BigDecimal.ZERO;
        }
        foodRepository.updateAvgRating(foodId, avgRating);
    }

    private ReviewDTO convertToDTO(FoodReview review) {
        ReviewDTO dto = new ReviewDTO();
        BeanUtils.copyProperties(review, dto);

        // 获取用户信息
        User user = userService.getUserById(review.getUserId());
        if (user != null) {
            dto.setUserName(user.getNickname());
            dto.setUserAvatar(user.getAvatar());
        }

        // 获取美食名称
        Food food = foodRepository.findById(review.getFoodId()).orElse(null);
        if (food != null) {
            dto.setFoodName(food.getName());
        }

        return dto;
    }
}
