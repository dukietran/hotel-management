package com.hotel.service;

import com.hotel.dto.EmployeeForm;
import com.hotel.dto.PasswordForm;
import com.hotel.dto.ProfileForm;
import com.hotel.dto.RegisterForm;
import com.hotel.model.BusinessException;
import com.hotel.model.Customer;
import com.hotel.model.Employee;
import com.hotel.model.Manager;
import com.hotel.model.Receptionist;
import com.hotel.model.User;
import com.hotel.repository.CustomerRepository;
import com.hotel.repository.EmployeeRepository;
import com.hotel.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/** Nghiệp vụ tài khoản: đăng ký, hồ sơ, mật khẩu, khách hàng tại quầy, nhân viên. */
@Service
@Transactional
public class AccountService {

    /** Độ dài tối thiểu của mật khẩu. */
    private static final int MIN_PASSWORD_LENGTH = 6;

    /** Truy cập bảng users (mọi người dùng). */
    private final UserRepository userRepository;
    /** Truy cập khách hàng trong bảng users. */
    private final CustomerRepository customerRepository;
    /** Truy cập nhân viên trong bảng users. */
    private final EmployeeRepository employeeRepository;
    /** Bộ mã hóa mật khẩu BCrypt. */
    private final PasswordEncoder passwordEncoder;

    /**
     * Khởi tạo đối tượng; Spring tự tiêm các phụ thuộc qua constructor (Dependency Injection).
     *
     * @param userRepository truy cập bảng users (mọi người dùng)
     * @param customerRepository truy cập khách hàng trong bảng users
     * @param employeeRepository truy cập nhân viên trong bảng users
     * @param passwordEncoder bộ mã hóa mật khẩu BCrypt
     */
    public AccountService(UserRepository userRepository, CustomerRepository customerRepository,
                          EmployeeRepository employeeRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ------------------------------------------------------------------ khách hàng tự đăng ký

    /**
     * Đăng ký tài khoản khách hàng: kiểm tra mật khẩu nhập lại, tên đăng nhập và email không trùng, độ dài mật khẩu;
     * mật khẩu được băm BCrypt trước khi lưu.
     *
     * @param form dữ liệu form đăng ký
     * @return khách hàng vừa tạo
     * @throws BusinessException nếu dữ liệu không hợp lệ hoặc bị trùng
     */
    public Customer register(RegisterForm form) {
        if (form.getPassword() == null || !form.getPassword().equals(form.getConfirmPassword())) {
            throw new BusinessException("Mật khẩu nhập lại không khớp.");
        }
        String username = form.getUsername().trim();
        if (userRepository.existsByUsername(username)) {
            throw new BusinessException("Tên đăng nhập \"" + username + "\" đã được sử dụng.");
        }
        checkEmailUnique(form.getEmail(), null);
        checkIdCardUnique(form.getIdCardNo(), null);
        Customer customer = new Customer(form.getFullName(), form.getPhone(), form.getEmail(), form.getIdCardNo());
        customer.setAccount(username, passwordEncoder.encode(form.getPassword()));
        return customerRepository.save(customer);
    }

    // ------------------------------------------------------------------ hồ sơ và mật khẩu

    /**
     * Lấy người dùng theo mã.
     *
     * @param userId mã người dùng
     * @return người dùng
     * @throws BusinessException nếu không tìm thấy
     */
    @Transactional(readOnly = true)
    public User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy người dùng."));
    }

    /**
     * Người dùng tự cập nhật hồ sơ; khách hàng được sửa thêm số CCCD. Email và CCCD không được trùng người khác.
     *
     * @param userId mã người dùng đang đăng nhập
     * @param form họ tên, email, số điện thoại, CCCD
     * @throws BusinessException nếu dữ liệu không hợp lệ hoặc bị trùng
     */
    public void updateProfile(Long userId, ProfileForm form) {
        User user = getUser(userId);
        checkEmailUnique(form.getEmail(), user.getId());
        user.updateProfile(form.getFullName(), form.getEmail(), form.getPhone());
        if (user instanceof Customer customer) {
            checkIdCardUnique(form.getIdCardNo(), customer.getId());
            customer.setIdCardNo(form.getIdCardNo());
        }
    }

    /**
     * Đổi mật khẩu: kiểm tra mật khẩu hiện tại, độ dài và nhập lại của mật khẩu mới, rồi lưu chuỗi băm mới.
     *
     * @param userId mã người dùng đang đăng nhập
     * @param form mật khẩu hiện tại, mật khẩu mới, nhập lại
     * @throws BusinessException nếu mật khẩu hiện tại sai hoặc mật khẩu mới không hợp lệ
     */
    public void changePassword(Long userId, PasswordForm form) {
        User user = getUser(userId);
        if (form.getCurrentPassword() == null
                || !passwordEncoder.matches(form.getCurrentPassword(), user.getPasswordHash())) {
            throw new BusinessException("Mật khẩu hiện tại không đúng.");
        }
        validateNewPassword(form.getNewPassword());
        if (!form.getNewPassword().equals(form.getConfirmPassword())) {
            throw new BusinessException("Mật khẩu mới nhập lại không khớp.");
        }
        user.changePasswordHash(passwordEncoder.encode(form.getNewPassword()));
    }

    // ------------------------------------------------------------------ khách hàng (lễ tân)

    /**
     * Tra cứu khách hàng theo họ tên, số điện thoại, CCCD hoặc email; để trống thì lấy tất cả.
     *
     * @param keyword từ khóa
     * @return danh sách khách hàng
     */
    @Transactional(readOnly = true)
    public List<Customer> searchCustomers(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return customerRepository.findAllByOrderByFullNameAsc();
        }
        return customerRepository.search(keyword.trim());
    }

    /**
     * Lấy khách hàng theo mã.
     *
     * @param customerId mã khách hàng
     * @return khách hàng
     * @throws BusinessException nếu không tìm thấy
     */
    @Transactional(readOnly = true)
    public Customer getCustomer(Long customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy khách hàng."));
    }

    /** Lễ tân tạo khách hàng chưa có tài khoản (khách đến quầy hoặc gọi điện). */
    public Customer createWalkInCustomer(String fullName, String phone, String idCardNo, String email) {
        checkEmailUnique(email, null);
        checkIdCardUnique(idCardNo, null);
        return customerRepository.save(new Customer(fullName, phone, email, idCardNo));
    }

    /**
     * Lễ tân cập nhật hồ sơ khách hàng (họ tên, email, số điện thoại, CCCD).
     *
     * @param customerId mã khách hàng
     * @param form dữ liệu hồ sơ
     * @throws BusinessException nếu dữ liệu không hợp lệ hoặc bị trùng
     */
    public void updateCustomer(Long customerId, ProfileForm form) {
        Customer customer = getCustomer(customerId);
        checkEmailUnique(form.getEmail(), customer.getId());
        checkIdCardUnique(form.getIdCardNo(), customer.getId());
        customer.updateProfile(form.getFullName(), form.getEmail(), form.getPhone());
        customer.setIdCardNo(form.getIdCardNo());
    }

    /** Khóa / mở khóa tài khoản; không cho tự khóa chính mình. */
    public void setLocked(Long userId, boolean locked, Long currentUserId) {
        if (userId.equals(currentUserId)) {
            throw new BusinessException("Bạn không thể tự khóa tài khoản của mình.");
        }
        User user = getUser(userId);
        if (locked) {
            user.lock();
        } else {
            user.unlock();
        }
    }

    // ------------------------------------------------------------------ nhân viên (quản lý)

    /**
     * Lấy danh sách nhân viên (lễ tân, quản lý).
     *
     * @return danh sách nhân viên
     */
    @Transactional(readOnly = true)
    public List<Employee> listEmployees() {
        return employeeRepository.findAllByOrderByIdAsc();
    }

    /** Tạo tài khoản nhân viên; vai trò quyết định lớp con được tạo (Receptionist hoặc Manager). */
    public Employee createEmployee(EmployeeForm form) {
        String username = form.getUsername() == null ? "" : form.getUsername().trim();
        if (!username.matches("^[a-zA-Z0-9_.]{4,50}$")) {
            throw new BusinessException("Tên đăng nhập 4-50 ký tự, chỉ gồm chữ không dấu, số, dấu chấm, gạch dưới.");
        }
        if (userRepository.existsByUsername(username)) {
            throw new BusinessException("Tên đăng nhập \"" + username + "\" đã được sử dụng.");
        }
        String code = form.getEmployeeCode() == null ? "" : form.getEmployeeCode().trim().toUpperCase();
        if (code.isEmpty()) {
            throw new BusinessException("Hãy nhập mã nhân viên.");
        }
        if (employeeRepository.existsByEmployeeCodeIgnoreCase(code)) {
            throw new BusinessException("Mã nhân viên " + code + " đã tồn tại.");
        }
        checkEmailUnique(form.getEmail(), null);
        validateNewPassword(form.getPassword());
        if (form.getRole() == null) {
            throw new BusinessException("Hãy chọn vai trò cho nhân viên.");
        }
        LocalDate hireDate = form.getHireDate() != null ? form.getHireDate() : LocalDate.now();
        Employee employee = switch (form.getRole()) {
            case RECEPTIONIST -> new Receptionist(form.getFullName(), form.getPhone(), form.getEmail(), code, hireDate);
            case MANAGER -> new Manager(form.getFullName(), form.getPhone(), form.getEmail(), code, hireDate);
            default -> throw new BusinessException("Vai trò nhân viên không hợp lệ.");
        };
        employee.setAccount(username, passwordEncoder.encode(form.getPassword()));
        return employeeRepository.save(employee);
    }

    /**
     * Quản lý đặt lại mật khẩu cho nhân viên.
     *
     * @param employeeId mã nhân viên
     * @param newPassword mật khẩu mới
     * @throws BusinessException nếu không tìm thấy nhân viên hoặc mật khẩu quá ngắn
     */
    public void resetPassword(Long employeeId, String newPassword) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy nhân viên."));
        validateNewPassword(newPassword);
        employee.changePasswordHash(passwordEncoder.encode(newPassword));
    }

    // ------------------------------------------------------------------ kiểm tra dữ liệu

    /**
     * Kiểm tra mật khẩu mới đủ độ dài tối thiểu.
     *
     * @param password mật khẩu mới
     * @throws BusinessException nếu quá ngắn
     */
    private void validateNewPassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw new BusinessException("Mật khẩu phải có ít nhất " + MIN_PASSWORD_LENGTH + " ký tự.");
        }
    }

    /**
     * Kiểm tra email chưa thuộc người dùng khác (bỏ qua chính người đang sửa).
     *
     * @param email email cần kiểm tra, để trống thì bỏ qua
     * @param exceptUserId mã người dùng được bỏ qua
     * @throws BusinessException nếu email đã được dùng
     */
    private void checkEmailUnique(String email, Long exceptUserId) {
        if (email == null || email.isBlank()) {
            return;
        }
        userRepository.findByEmailIgnoreCase(email.trim())
                .filter(other -> !other.getId().equals(exceptUserId))
                .ifPresent(other -> {
                    throw new BusinessException("Email " + email.trim() + " đã được sử dụng.");
                });
    }

    /**
     * Kiểm tra số CCCD/hộ chiếu chưa thuộc khách hàng khác.
     *
     * @param idCardNo số giấy tờ, để trống thì bỏ qua
     * @param exceptCustomerId mã khách hàng được bỏ qua
     * @throws BusinessException nếu số giấy tờ đã thuộc khách khác
     */
    private void checkIdCardUnique(String idCardNo, Long exceptCustomerId) {
        if (idCardNo == null || idCardNo.isBlank()) {
            return;
        }
        customerRepository.findByIdCardNo(idCardNo.trim())
                .filter(other -> !other.getId().equals(exceptCustomerId))
                .ifPresent(other -> {
                    throw new BusinessException("Số CCCD/hộ chiếu " + idCardNo.trim() + " đã thuộc về khách hàng khác.");
                });
    }
}
