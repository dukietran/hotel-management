package com.hotel.service;

import com.hotel.dto.PromotionForm;
import com.hotel.dto.RoomForm;
import com.hotel.dto.RoomTypeForm;
import com.hotel.dto.ServiceForm;
import com.hotel.model.Amenity;
import com.hotel.model.BusinessException;
import com.hotel.model.ExtraService;
import com.hotel.model.Promotion;
import com.hotel.model.Review;
import com.hotel.model.Room;
import com.hotel.model.RoomType;
import com.hotel.repository.AmenityRepository;
import com.hotel.repository.BookingRepository;
import com.hotel.repository.BookingRoomRepository;
import com.hotel.repository.ExtraServiceRepository;
import com.hotel.repository.PromotionRepository;
import com.hotel.repository.ReviewRepository;
import com.hotel.repository.RoomRepository;
import com.hotel.repository.RoomTypeRepository;
import com.hotel.repository.ServiceUsageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Quản lý danh mục: loại phòng, phòng, tiện nghi, dịch vụ, khuyến mãi, đánh giá. */
@Service
@Transactional
public class CatalogService {

    /** Truy cập bảng room_types (loại phòng). */
    private final RoomTypeRepository roomTypeRepository;
    /** Truy cập bảng rooms (phòng). */
    private final RoomRepository roomRepository;
    /** Truy cập bảng amenities (tiện nghi). */
    private final AmenityRepository amenityRepository;
    /** Truy cập bảng services (dịch vụ). */
    private final ExtraServiceRepository extraServiceRepository;
    /** Truy cập bảng promotions (khuyến mãi). */
    private final PromotionRepository promotionRepository;
    /** Truy cập bảng reviews (đánh giá). */
    private final ReviewRepository reviewRepository;
    /** Truy cập bảng booking_rooms (phòng trong đơn). */
    private final BookingRoomRepository bookingRoomRepository;
    /** Truy cập bảng service_usages (dịch vụ đã dùng). */
    private final ServiceUsageRepository serviceUsageRepository;
    /** Truy cập bảng bookings (đơn đặt phòng). */
    private final BookingRepository bookingRepository;

    /**
     * Khởi tạo đối tượng; Spring tự tiêm các phụ thuộc qua constructor (Dependency Injection).
     *
     * @param roomTypeRepository truy cập bảng room_types (loại phòng)
     * @param roomRepository truy cập bảng rooms (phòng)
     * @param amenityRepository truy cập bảng amenities (tiện nghi)
     * @param extraServiceRepository truy cập bảng services (dịch vụ)
     * @param promotionRepository truy cập bảng promotions (khuyến mãi)
     * @param reviewRepository truy cập bảng reviews (đánh giá)
     * @param bookingRoomRepository truy cập bảng booking_rooms (phòng trong đơn)
     * @param serviceUsageRepository truy cập bảng service_usages (dịch vụ đã dùng)
     * @param bookingRepository truy cập bảng bookings (đơn đặt phòng)
     */
    public CatalogService(RoomTypeRepository roomTypeRepository, RoomRepository roomRepository,
                          AmenityRepository amenityRepository, ExtraServiceRepository extraServiceRepository,
                          PromotionRepository promotionRepository, ReviewRepository reviewRepository,
                          BookingRoomRepository bookingRoomRepository, ServiceUsageRepository serviceUsageRepository,
                          BookingRepository bookingRepository) {
        this.roomTypeRepository = roomTypeRepository;
        this.roomRepository = roomRepository;
        this.amenityRepository = amenityRepository;
        this.extraServiceRepository = extraServiceRepository;
        this.promotionRepository = promotionRepository;
        this.reviewRepository = reviewRepository;
        this.bookingRoomRepository = bookingRoomRepository;
        this.serviceUsageRepository = serviceUsageRepository;
        this.bookingRepository = bookingRepository;
    }

    // ------------------------------------------------------------------ loại phòng

    /**
     * Lấy mọi loại phòng, giá thấp trước.
     *
     * @return danh sách loại phòng
     */
    @Transactional(readOnly = true)
    public List<RoomType> listRoomTypes() {
        return roomTypeRepository.findAllByOrderByBasePriceAsc();
    }

    /**
     * Lấy loại phòng theo mã.
     *
     * @param id mã loại phòng
     * @return loại phòng
     * @throws BusinessException nếu không tìm thấy
     */
    @Transactional(readOnly = true)
    public RoomType getRoomType(Long id) {
        return roomTypeRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy loại phòng."));
    }

    /**
     * Thêm mới (id rỗng) hoặc cập nhật loại phòng kèm danh sách tiện nghi; tên loại phòng không được trùng.
     *
     * @param form dữ liệu form loại phòng
     * @return loại phòng đã lưu
     * @throws BusinessException nếu trùng tên hoặc dữ liệu không hợp lệ
     */
    public RoomType saveRoomType(RoomTypeForm form) {
        String name = form.getName() == null ? "" : form.getName().trim();
        RoomType type;
        if (form.getId() == null) {
            if (roomTypeRepository.existsByNameIgnoreCase(name)) {
                throw new BusinessException("Loại phòng \"" + name + "\" đã tồn tại.");
            }
            type = new RoomType(name, form.getDescription(), form.getBasePrice(), form.getCapacity(), form.getImageUrl());
        } else {
            type = getRoomType(form.getId());
            if (!type.getName().equalsIgnoreCase(name) && roomTypeRepository.existsByNameIgnoreCase(name)) {
                throw new BusinessException("Loại phòng \"" + name + "\" đã tồn tại.");
            }
            type.update(name, form.getDescription(), form.getBasePrice(), form.getCapacity(), form.getImageUrl());
        }
        List<Long> ids = form.getAmenityIds() == null ? List.of() : form.getAmenityIds();
        type.replaceAmenities(amenityRepository.findAllById(ids));
        return roomTypeRepository.save(type);
    }

    /**
     * Đếm số phòng thuộc một loại phòng.
     *
     * @param roomTypeId mã loại phòng
     * @return số phòng
     */
    @Transactional(readOnly = true)
    public long countRoomsOfType(Long roomTypeId) {
        return roomRepository.countByRoomTypeId(roomTypeId);
    }

    /**
     * Xóa loại phòng; không cho xóa loại đang có phòng.
     *
     * @param id mã loại phòng
     * @throws BusinessException nếu loại phòng còn phòng
     */
    public void deleteRoomType(Long id) {
        long rooms = roomRepository.countByRoomTypeId(id);
        if (rooms > 0) {
            throw new BusinessException("Loại phòng đang có " + rooms + " phòng, không thể xóa.");
        }
        roomTypeRepository.delete(getRoomType(id));
    }

    // ------------------------------------------------------------------ phòng

    /**
     * Lấy mọi phòng, sắp theo tầng rồi số phòng (trang quản lý phòng).
     *
     * @return danh sách phòng
     */
    @Transactional(readOnly = true)
    public List<Room> listRooms() {
        return roomRepository.findAllByOrderByFloorAscRoomNumberAsc();
    }

    /**
     * Lấy phòng theo mã.
     *
     * @param id mã phòng
     * @return phòng
     * @throws BusinessException nếu không tìm thấy
     */
    @Transactional(readOnly = true)
    public Room getRoom(Long id) {
        return roomRepository.findById(id).orElseThrow(() -> new BusinessException("Không tìm thấy phòng."));
    }

    /**
     * Thêm mới (id rỗng) hoặc cập nhật phòng; số phòng không được trùng.
     *
     * @param form số phòng, tầng, loại phòng
     * @return phòng đã lưu
     * @throws BusinessException nếu trùng số phòng hoặc dữ liệu không hợp lệ
     */
    public Room saveRoom(RoomForm form) {
        String number = form.getRoomNumber() == null ? "" : form.getRoomNumber().trim();
        RoomType type = form.getRoomTypeId() == null ? null : getRoomType(form.getRoomTypeId());
        Room room;
        if (form.getId() == null) {
            if (roomRepository.existsByRoomNumberIgnoreCase(number)) {
                throw new BusinessException("Phòng " + number + " đã tồn tại.");
            }
            room = new Room(number, form.getFloor(), type);
        } else {
            room = getRoom(form.getId());
            if (!room.getRoomNumber().equalsIgnoreCase(number) && roomRepository.existsByRoomNumberIgnoreCase(number)) {
                throw new BusinessException("Phòng " + number + " đã tồn tại.");
            }
            room.update(number, form.getFloor(), type);
        }
        return roomRepository.save(room);
    }

    /**
     * Xóa phòng; phòng đã có lịch sử đặt thì không xóa được (nên chuyển sang Bảo trì).
     *
     * @param id mã phòng
     * @throws BusinessException nếu phòng đã từng được đặt
     */
    public void deleteRoom(Long id) {
        if (bookingRoomRepository.existsByRoomId(id)) {
            throw new BusinessException("Phòng đã có lịch sử đặt phòng nên không thể xóa. "
                    + "Hãy chuyển sang \"Bảo trì\" nếu tạm ngừng sử dụng.");
        }
        roomRepository.delete(getRoom(id));
    }

    // ------------------------------------------------------------------ tiện nghi

    /**
     * Lấy mọi tiện nghi, sắp theo tên.
     *
     * @return danh sách tiện nghi
     */
    @Transactional(readOnly = true)
    public List<Amenity> listAmenities() {
        return amenityRepository.findAllByOrderByNameAsc();
    }

    /**
     * Thêm tiện nghi mới, không trùng tên.
     *
     * @param name tên tiện nghi
     * @return tiện nghi đã lưu
     * @throws BusinessException nếu trùng tên hoặc để trống
     */
    public Amenity addAmenity(String name) {
        if (name != null && amenityRepository.existsByNameIgnoreCase(name.trim())) {
            throw new BusinessException("Tiện nghi \"" + name.trim() + "\" đã tồn tại.");
        }
        return amenityRepository.save(new Amenity(name));
    }

    /**
     * Xóa tiện nghi: gỡ tiện nghi khỏi mọi loại phòng trước rồi mới xóa.
     *
     * @param id mã tiện nghi
     * @throws BusinessException nếu không tìm thấy
     */
    public void deleteAmenity(Long id) {
        Amenity amenity = amenityRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy tiện nghi."));
        roomTypeRepository.findAll().forEach(type -> type.removeAmenity(amenity));
        amenityRepository.delete(amenity);
    }

    // ------------------------------------------------------------------ dịch vụ

    /**
     * Lấy mọi dịch vụ (cả đang bán và đã ngừng), sắp theo tên.
     *
     * @return danh sách dịch vụ
     */
    @Transactional(readOnly = true)
    public List<ExtraService> listServices() {
        return extraServiceRepository.findAllByOrderByNameAsc();
    }

    /**
     * Lấy các dịch vụ đang bán để lễ tân chọn khi ghi dịch vụ.
     *
     * @return danh sách dịch vụ đang bán
     */
    @Transactional(readOnly = true)
    public List<ExtraService> listActiveServices() {
        return extraServiceRepository.findByActiveTrueOrderByNameAsc();
    }

    /**
     * Lấy dịch vụ theo mã.
     *
     * @param id mã dịch vụ
     * @return dịch vụ
     * @throws BusinessException nếu không tìm thấy
     */
    @Transactional(readOnly = true)
    public ExtraService getService(Long id) {
        return extraServiceRepository.findById(id).orElseThrow(() -> new BusinessException("Không tìm thấy dịch vụ."));
    }

    /**
     * Thêm mới (id rỗng) hoặc cập nhật dịch vụ; tên dịch vụ không được trùng.
     *
     * @param form tên, đơn vị tính, đơn giá
     * @return dịch vụ đã lưu
     * @throws BusinessException nếu trùng tên hoặc dữ liệu không hợp lệ
     */
    public ExtraService saveService(ServiceForm form) {
        String name = form.getName() == null ? "" : form.getName().trim();
        ExtraService service;
        if (form.getId() == null) {
            if (extraServiceRepository.existsByNameIgnoreCase(name)) {
                throw new BusinessException("Dịch vụ \"" + name + "\" đã tồn tại.");
            }
            service = new ExtraService(name, form.getUnit(), form.getUnitPrice());
        } else {
            service = getService(form.getId());
            if (!service.getName().equalsIgnoreCase(name) && extraServiceRepository.existsByNameIgnoreCase(name)) {
                throw new BusinessException("Dịch vụ \"" + name + "\" đã tồn tại.");
            }
            service.update(name, form.getUnit(), form.getUnitPrice());
        }
        return extraServiceRepository.save(service);
    }

    /**
     * Ngừng bán hoặc mở bán lại dịch vụ.
     *
     * @param id mã dịch vụ
     */
    public void toggleService(Long id) {
        getService(id).toggleActive();
    }

    /**
     * Xóa dịch vụ; dịch vụ đã có khách dùng thì chỉ được ngừng, không xóa.
     *
     * @param id mã dịch vụ
     * @throws BusinessException nếu dịch vụ đã được dùng
     */
    public void deleteService(Long id) {
        if (serviceUsageRepository.existsByServiceId(id)) {
            throw new BusinessException("Dịch vụ đã được khách sử dụng nên không thể xóa. Hãy chọn \"Ngừng cung cấp\".");
        }
        extraServiceRepository.delete(getService(id));
    }

    // ------------------------------------------------------------------ khuyến mãi

    /**
     * Lấy mọi khuyến mãi, hạn dùng xa nhất trước.
     *
     * @return danh sách khuyến mãi
     */
    @Transactional(readOnly = true)
    public List<Promotion> listPromotions() {
        return promotionRepository.findAllByOrderByValidToDesc();
    }

    /**
     * Lấy khuyến mãi theo mã.
     *
     * @param id mã khuyến mãi
     * @return khuyến mãi
     * @throws BusinessException nếu không tìm thấy
     */
    @Transactional(readOnly = true)
    public Promotion getPromotion(Long id) {
        return promotionRepository.findById(id).orElseThrow(() -> new BusinessException("Không tìm thấy khuyến mãi."));
    }

    /**
     * Thêm mới (id rỗng) hoặc cập nhật khuyến mãi; mã khuyến mãi không được trùng.
     *
     * @param form dữ liệu form khuyến mãi
     * @return khuyến mãi đã lưu
     * @throws BusinessException nếu trùng mã hoặc dữ liệu không hợp lệ
     */
    public Promotion savePromotion(PromotionForm form) {
        String code = form.getCode() == null ? "" : form.getCode().trim();
        Promotion promotion;
        if (form.getId() == null) {
            if (promotionRepository.existsByCodeIgnoreCase(code)) {
                throw new BusinessException("Mã khuyến mãi " + code.toUpperCase() + " đã tồn tại.");
            }
            promotion = new Promotion(code, form.getDescription(), form.getDiscountType(), form.getDiscountValue(),
                    form.getValidFrom(), form.getValidTo());
        } else {
            promotion = getPromotion(form.getId());
            if (!promotion.getCode().equalsIgnoreCase(code) && promotionRepository.existsByCodeIgnoreCase(code)) {
                throw new BusinessException("Mã khuyến mãi " + code.toUpperCase() + " đã tồn tại.");
            }
            promotion.update(code, form.getDescription(), form.getDiscountType(), form.getDiscountValue(),
                    form.getValidFrom(), form.getValidTo());
        }
        return promotionRepository.save(promotion);
    }

    /**
     * Bật hoặc tắt mã khuyến mãi.
     *
     * @param id mã khuyến mãi
     */
    public void togglePromotion(Long id) {
        getPromotion(id).toggleActive();
    }

    /**
     * Xóa khuyến mãi; mã đã dùng cho đơn nào thì chỉ được tắt, không xóa.
     *
     * @param id mã khuyến mãi
     * @throws BusinessException nếu mã đã được dùng
     */
    public void deletePromotion(Long id) {
        if (bookingRepository.existsByPromotionId(id)) {
            throw new BusinessException("Mã khuyến mãi đã được dùng cho đơn đặt phòng nên không thể xóa. Hãy chọn \"Tắt\".");
        }
        promotionRepository.delete(getPromotion(id));
    }

    // ------------------------------------------------------------------ đánh giá

    /**
     * Lấy mọi đánh giá, mới nhất trước (trang kiểm duyệt).
     *
     * @return danh sách đánh giá
     */
    @Transactional(readOnly = true)
    public List<Review> listReviews() {
        return reviewRepository.findAllByOrderByCreatedAtDesc();
    }

    /**
     * Lấy các đánh giá đang hiển thị (trang chủ).
     *
     * @return danh sách đánh giá
     */
    @Transactional(readOnly = true)
    public List<Review> listVisibleReviews() {
        return reviewRepository.findByHiddenFalseOrderByCreatedAtDesc();
    }

    /**
     * Lấy các đánh giá đang hiển thị của những đơn có đặt loại phòng này (trang chi tiết loại phòng).
     *
     * @param roomTypeId mã loại phòng
     * @return danh sách đánh giá
     */
    @Transactional(readOnly = true)
    public List<Review> listVisibleReviewsOf(Long roomTypeId) {
        return reviewRepository.findVisibleByRoomType(roomTypeId);
    }

    /**
     * Ẩn hoặc hiện lại một đánh giá.
     *
     * @param reviewId mã đánh giá
     * @param hidden true để ẩn, false để hiện
     * @throws BusinessException nếu không tìm thấy
     */
    public void setReviewHidden(Long reviewId, boolean hidden) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy đánh giá."));
        if (hidden) {
            review.hide();
        } else {
            review.show();
        }
    }
}
