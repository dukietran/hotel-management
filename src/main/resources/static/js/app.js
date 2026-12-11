/* Thanh Bình Hotel – tiện ích giao diện nhỏ (không phụ thuộc thư viện ngoài Bootstrap). */
(function () {
    'use strict';

    /** Bộ định dạng số theo kiểu Việt Nam (dấu chấm ngăn cách hàng nghìn). */
    const money = new Intl.NumberFormat('vi-VN');

    /**
     * Định dạng số tiền, ví dụ 1.200.000 đ.
     * @param {number} value số tiền
     * @returns {string} chuỗi số tiền đã làm tròn
     */
    const formatMoney = (value) => money.format(Math.round(value)) + ' đ';

    /**
     * Cộng thêm số ngày vào một ngày dạng yyyy-MM-dd.
     * @param {string} isoDate ngày gốc, ví dụ 2026-12-07
     * @param {number} days số ngày cần cộng
     * @returns {string} ngày mới dạng yyyy-MM-dd
     */
    function addDays(isoDate, days) {
        const d = new Date(isoDate + 'T00:00:00');
        d.setDate(d.getDate() + days);
        /** Thêm số 0 phía trước cho đủ 2 chữ số, ví dụ 7 → "07". */
        const pad = (n) => String(n).padStart(2, '0');
        return d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate());
    }

    // 1. Ngày trả phòng luôn sau ngày nhận phòng (áp dụng cho mọi form có cặp ô ngày)
    document.querySelectorAll('form').forEach((form) => {
        const checkIn = form.querySelector('input[name="checkIn"], input[name="checkInDate"]');
        const checkOut = form.querySelector('input[name="checkOut"], input[name="checkOutDate"]');
        if (!checkIn || !checkOut || checkIn.type !== 'date' || checkOut.type !== 'date') {
            return;
        }
        /** Đặt ngày trả nhỏ nhất = ngày nhận + 1; nếu ngày trả đang sai thì sửa lại. */
        const sync = () => {
            if (!checkIn.value) {
                return;
            }
            const minOut = addDays(checkIn.value, 1);
            checkOut.min = minOut;
            if (!checkOut.value || checkOut.value <= checkIn.value) {
                checkOut.value = minOut;
            }
        };
        checkIn.addEventListener('change', sync);
        sync();
    });

    // 2. Chọn phòng ở trang tìm kiếm: cập nhật số phòng, sức chứa, tạm tính
    const picker = document.getElementById('roomPicker');
    if (picker) {
        const bar = picker.querySelector('.picker-bar');
        const nights = Number(bar.dataset.nights || 1);
        const guests = Number(bar.dataset.guests || 1);
        /** Đếm số phòng đã tích, cộng sức chứa và tạm tính tiền; cảnh báo nếu chưa đủ chỗ cho số khách. */
        const update = () => {
            let count = 0, capacity = 0, total = 0;
            picker.querySelectorAll('.room-check').forEach((cb) => {
                cb.closest('.room-option').classList.toggle('selected', cb.checked);
                if (cb.checked) {
                    count++;
                    capacity += Number(cb.dataset.capacity);
                    total += Number(cb.dataset.price) * nights;
                }
            });
            document.getElementById('pickCount').textContent = count;
            document.getElementById('pickCapacity').textContent = capacity;
            document.getElementById('pickTotal').textContent = formatMoney(total);
            document.getElementById('pickWarning').hidden = count === 0 || capacity >= guests;
            document.getElementById('pickSubmit').disabled = count === 0;
        };
        picker.addEventListener('change', update);
        update();
    }

    // 3. Trang đăng nhập: bấm tài khoản demo để điền sẵn
    document.querySelectorAll('[data-demo-user]').forEach((btn) => {
        btn.addEventListener('click', () => {
            document.getElementById('username').value = btn.dataset.demoUser;
            document.getElementById('password').value = '123456';
            document.getElementById('password').focus();
        });
    });

    // 4. Đặt phòng tại quầy: khách có sẵn hoặc khách mới
    const modeExisting = document.getElementById('modeExisting');
    const modeNew = document.getElementById('modeNew');
    if (modeExisting && modeNew) {
        const existingBox = document.getElementById('existingCustomer');
        const newBox = document.getElementById('newCustomer');
        /** Hiện phần nhập khách mới hoặc chọn khách có sẵn, khóa các ô của phần đang ẩn để không gửi lên máy chủ. */
        const apply = () => {
            const isNew = modeNew.checked;
            existingBox.hidden = isNew;
            newBox.hidden = !isNew;
            existingBox.querySelectorAll('select, input').forEach((el) => { el.disabled = isNew; });
            newBox.querySelectorAll('input').forEach((el) => { el.disabled = !isNew; });
            document.getElementById('newCustomerName').required = isNew;
            document.getElementById('newCustomerPhone').required = isNew;
        };
        modeExisting.addEventListener('change', apply);
        modeNew.addEventListener('change', apply);
        apply();
    }

    // 5. Thu tiền: hiện ô nhập theo hình thức thanh toán, tính tiền thối
    const paymentForm = document.getElementById('paymentForm');
    if (paymentForm) {
        const amount = paymentForm.querySelector('#amount');
        const cash = paymentForm.querySelector('#cashReceived');
        const changeDue = paymentForm.querySelector('#changeDue');
        /** Chỉ hiện và bật các ô của hình thức thanh toán đang chọn (tiền mặt, thẻ, chuyển khoản). */
        const applyMethod = () => {
            const method = paymentForm.querySelector('input[name="method"]:checked').value;
            paymentForm.querySelectorAll('.pay-fields').forEach((box) => {
                const active = box.dataset.method === method;
                box.hidden = !active;
                box.querySelectorAll('input').forEach((el) => { el.disabled = !active; });
            });
            paymentForm.querySelector('#approvalCode').required = method === 'CARD';
            paymentForm.querySelector('#transactionRef').required = method === 'TRANSFER';
            cash.required = method === 'CASH';
        };
        /** Tính tiền thối lại = tiền khách đưa − số tiền thanh toán (không âm). */
        const updateChange = () => {
            const diff = Number(cash.value || 0) - Number(amount.value || 0);
            changeDue.textContent = formatMoney(Math.max(0, diff));
        };
        paymentForm.querySelectorAll('input[name="method"]').forEach((r) => r.addEventListener('change', applyMethod));
        cash.addEventListener('input', updateChange);
        amount.addEventListener('input', updateChange);
        applyMethod();
        updateChange();
    }

    // 6. Hộp thoại xác nhận cho form có thuộc tính data-confirm (thay cho window.confirm)
    const modalEl = document.getElementById('confirmModal');
    if (modalEl && window.bootstrap) {
        const modal = new bootstrap.Modal(modalEl);
        let pendingForm = null;
        document.querySelectorAll('form[data-confirm]').forEach((form) => {
            form.addEventListener('submit', (event) => {
                if (form.dataset.confirmed === 'yes') {
                    return;
                }
                event.preventDefault();
                pendingForm = form;
                document.getElementById('confirmModalText').textContent = form.dataset.confirm;
                modal.show();
            });
        });
        document.getElementById('confirmModalOk').addEventListener('click', () => {
            if (pendingForm) {
                pendingForm.dataset.confirmed = 'yes';
                modal.hide();
                pendingForm.requestSubmit ? pendingForm.requestSubmit() : pendingForm.submit();
            }
        });
    }

    // 7. Form loại phòng: xem trước ảnh minh họa
    const imageSelect = document.getElementById('imageUrl');
    const imagePreview = document.getElementById('imagePreview');
    if (imageSelect && imagePreview) {
        imageSelect.addEventListener('change', () => { imagePreview.src = imageSelect.value; });
    }
})();
