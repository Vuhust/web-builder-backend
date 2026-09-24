package com.sitebuilder.backend.service.templates;

import static com.sitebuilder.backend.service.templates.TemplatePuck.*;
import static com.sitebuilder.backend.service.templates.TemplateLayouts.Copy;

/**
 * Distinct page <strong>forms</strong> (block order, section types, page count) — not just swapped text.
 */
public final class TemplateLayoutForms {

  private TemplateLayoutForms() {}

  public enum Form {
    SAAS_ONEPAGE,
    SAAS_DEMO_SPLIT,
    APP_MOBILE,
    STARTUP_SINGLE_SCROLL,
    SHOP_GRID_FIRST,
    SHOP_LOOKBOOK,
    RESTAURANT_MENU,
    CAFE_MENU,
    CORP_MULTI,
    CORP_TRUST,
    LAW_PROFESSIONAL,
    PORTFOLIO_GALLERY,
    PORTFOLIO_PHOTO,
    AGENCY_CREATIVE,
    EVENT_CONFERENCE,
    EVENT_WEDDING,
    NONPROFIT,
    REALESTATE_LISTINGS,
    SPA_MENU,
    GYM_MEMBERSHIP,
    COURSE_ONLINE,
    HOTEL_RESORT,
    TRAVEL_TOURS,
    AUTO_SHOWROOM,
    CLINIC_BOOKING,
    COACH_PERSONAL,
    DEVTOOLS_DOCS,
    MINIMAL,
    MAGAZINE_EDITORIAL
  }

  public static String build(Form form, Copy c) {
    return switch (form) {
      case SAAS_ONEPAGE -> TemplateLayouts.landingOnePage(c);
      case SAAS_DEMO_SPLIT -> saasDemoSplit(c);
      case APP_MOBILE -> appMobile(c);
      case STARTUP_SINGLE_SCROLL -> startupSingleScroll(c);
      case SHOP_GRID_FIRST -> shopGridFirst(c);
      case SHOP_LOOKBOOK -> shopLookbook(c);
      case RESTAURANT_MENU -> restaurantMenu(c);
      case CAFE_MENU -> cafeMenu(c);
      case CORP_MULTI -> TemplateLayouts.corpMulti(c);
      case CORP_TRUST -> corpTrust(c);
      case LAW_PROFESSIONAL -> lawProfessional(c);
      case PORTFOLIO_GALLERY -> portfolioGallery(c);
      case PORTFOLIO_PHOTO -> portfolioPhoto(c);
      case AGENCY_CREATIVE -> agencyCreative(c);
      case EVENT_CONFERENCE -> eventConference(c);
      case EVENT_WEDDING -> eventWedding(c);
      case NONPROFIT -> nonprofit(c);
      case REALESTATE_LISTINGS -> realEstateListings(c);
      case SPA_MENU -> spaMenu(c);
      case GYM_MEMBERSHIP -> gymMembership(c);
      case COURSE_ONLINE -> courseOnline(c);
      case HOTEL_RESORT -> hotelResort(c);
      case TRAVEL_TOURS -> travelTours(c);
      case AUTO_SHOWROOM -> autoShowroom(c);
      case CLINIC_BOOKING -> clinicBooking(c);
      case COACH_PERSONAL -> coachPersonal(c);
      case DEVTOOLS_DOCS -> devtoolsDocs(c);
      case MINIMAL -> TemplateLayouts.minimal(c);
      case MAGAZINE_EDITORIAL -> magazineEditorial(c);
    };
  }

  /** SaaS product demo: split hero, pros/cons, pricing section only. */
  static String saasDemoSplit(Copy c) {
    resetIds();
    String home =
        doc(
            "Trang chủ",
            hero(c.heroTitle, c.brand, c.heroDesc, "left", "Xem demo", "#bang-gia"),
            logoCloud("Tích hợp với", c.logos),
            featureSplit("Demo sản phẩm", c.splitTitle, c.splitBody, "right", c.primaryCta, "#bang-gia"),
            prosCons(
                "So với làm thủ công",
                "Ưu điểm",
                "Hạn chế",
                new String[] {"Tự động hóa", "Báo cáo realtime", "Onboarding nhanh"},
                new String[] {"Cần thời gian setup ban đầu"}),
            featureGrid("Tính năng chính", c.featureIntro, "3", c.features));

    String pricing =
        doc("Bảng giá", pricing("Chọn gói", c.pricingIntro, c.plans), iconList("Mọi gói gồm", c.includes));

    String faqDoc = doc("FAQ", faq("Hỗ trợ kỹ thuật", c.faq));

    String contact =
        doc(
            "Liên hệ",
            contactForm("Đặt lịch demo", "Sales gọi lại trong 24h."),
            contactBlock("Văn phòng", c.address, c.phone, c.email, c.hours),
            footer(c.brand, c.footerBlurb, "© 2026 " + c.brand));

    return snapshot(
        pageEntry("home", "Trang chủ", "Trang chủ", true, false, 10, home),
        pageEntry("bang-gia", "Bảng giá", "Bảng giá", false, true, 20, pricing),
        pageEntry("faq", "FAQ", "FAQ", false, true, 30, faqDoc),
        pageEntry("lien-he", "Liên hệ", "Liên hệ", false, true, 40, contact));
  }

  /** App store landing: screenshots gallery, no pricing table on home. */
  static String appMobile(Copy c) {
    resetIds();
    String home =
        doc(
            "Trang chủ",
            banner(c.promo, "Tải ngay", "#tai-app", "brand"),
            hero(c.heroTitle, c.brand, c.heroDesc, "center", c.primaryCta, "#tai-app"),
            gallery("Giao diện app", "3", 6),
            steps("Bắt đầu trong 3 bước", "", c.steps),
            trust("App store", "Rating", "4.8", "Tải", "50k+", "Bảo mật", "SSL", "Hỗ trợ", "VN"));

    String download =
        doc(
            "Tải app",
            iconList("Tại sao tải " + c.brand, c.includes),
            testimonials("Review trên store", c.reviews),
            cta("Sẵn sàng trải nghiệm?", c.midCtaDesc, c.primaryCta, "#lien-he"));

    String contact = doc("Liên hệ", contactForm("Hỗ trợ app", "Mô tả lỗi hoặc góp ý."), social("Theo dõi", "Facebook", "#", "TikTok", "#"));

    return snapshot(
        pageEntry("home", "Trang chủ", "Trang chủ", true, false, 10, home),
        pageEntry("tai-app", "Tải app", "Tải app", false, true, 20, download),
        pageEntry("lien-he", "Liên hệ", "Liên hệ", false, true, 30, contact));
  }

  /** Startup: one long scroll page — no #sections. */
  static String startupSingleScroll(Copy c) {
    resetIds();
    String home =
        doc(
            "Trang chủ",
            banner(c.promo, c.primaryCta, "#", "dark"),
            hero(c.heroTitle, c.brand, c.heroDesc, "center", c.primaryCta, "#lien-he"),
            quote(c.quote, c.quoteAuthor, c.quoteRole),
            stats(c.statLabels),
            timeline("Roadmap", c.timeline),
            pricing("Gói tham gia", c.pricingIntro, c.plans),
            newsletter("Join waitlist", "Nhận tin khi mở beta."),
            contactForm("Liên hệ founder", "Email · LinkedIn · pitch deck."),
            footer(c.brand, c.footerBlurb, "© 2026 " + c.brand));

    return snapshot(pageEntry("home", "Trang chủ", "Trang chủ", true, false, 10, home));
  }

  /** E-commerce: products above the fold, gallery catalog. */
  static String shopGridFirst(Copy c) {
    resetIds();
    String home =
        doc(
            "Trang chủ",
            banner(c.promo, "Mua ngay", "#san-pham", "soft"),
            products("Bán chạy tuần này", c.featureIntro, c.products),
            trust("Cam kết", "Đổi trả", "7 ngày", "Ship", "2–3 ngày", "COD", "Có", "CSKH", "Zalo"),
            hero(c.heroTitle, c.brand, c.heroDesc, "left", "Xem tất cả", "#san-pham"));

    String catalog =
        doc(
            "Sản phẩm",
            products("Toàn bộ danh mục", "Thêm ảnh sản phẩm trong Builder.", c.products),
            gallery("Lookbook", "3", 9),
            featureGrid("Vì sao chọn shop", c.featureIntro, "2", c.features));

    String offer = doc("Ưu đãi", pricing("Combo / membership", c.pricingIntro, c.plans), testimonials("Review", c.reviews));

    String contact =
        doc(
            "Liên hệ",
            contactForm("Đặt hàng", "SĐT — shop gọi xác nhận."),
            contactBlock("Cửa hàng", c.address, c.phone, c.email, c.hours),
            footer(c.brand, c.footerBlurb, "© 2026 " + c.brand));

    return snapshot(
        pageEntry("home", "Trang chủ", "Trang chủ", true, false, 10, home),
        pageEntry("san-pham", "Sản phẩm", "Sản phẩm", false, true, 20, catalog),
        pageEntry("uu-dai", "Ưu đãi", "Ưu đãi", false, true, 30, offer),
        pageEntry("lien-he", "Liên hệ", "Liên hệ", false, true, 40, contact));
  }

  /** Luxury / editorial shop: quote → hero → products. */
  static String shopLookbook(Copy c) {
    resetIds();
    String home =
        doc(
            "Trang chủ",
            quote(c.quote, c.quoteAuthor, c.quoteRole),
            hero(c.heroTitle, c.brand, c.heroDesc, "center", "Khám phá", "#bo-suu-tap"),
            products("Bộ sưu tập", c.featureIntro, c.products),
            logoCloud("Đối tác", c.logos));

    String collection =
        doc(
            "Bộ sưu tập",
            gallery("Lookbook", "4", 8),
            featureSplit("Câu chuyện thương hiệu", c.splitTitle, c.splitBody, "left", "Đọc thêm", "#lien-he"),
            newsletter("Nhận lookbook mới", "Ưu đãi thành viên."));

    String contact =
        doc(
            "Liên hệ",
            contactBlock("Showroom", c.address, c.phone, c.email, c.hours),
            contactForm("Đặt lịch thử / tư vấn", ""),
            social("Social", "Instagram", "#", "Pinterest", "#"));

    return snapshot(
        pageEntry("home", "Trang chủ", "Trang chủ", true, false, 10, home),
        pageEntry("bo-suu-tap", "Bộ sưu tập", "Bộ sưu tập", false, true, 20, collection),
        pageEntry("lien-he", "Liên hệ", "Liên hệ", false, true, 30, contact));
  }

  /** Restaurant: menu products + gallery, booking section. */
  static String restaurantMenu(Copy c) {
    resetIds();
    String home =
        doc(
            "Trang chủ",
            hero(c.heroTitle, c.brand, c.heroDesc, "center", c.primaryCta, "#dat-ban"),
            products("Thực đơn nổi bật", "Set / món signature — chỉnh giá trong Builder.", c.products),
            gallery("Không gian", "3", 6),
            timeline("Lịch sử", c.timeline));

    String booking =
        doc(
            "Đặt bàn",
            pricing("Set menu / private dining", c.pricingIntro, c.plans),
            contactForm("Giữ chỗ", "Số người · ngày giờ · ghi chú."),
            trust("Cam kết", "Giữ chỗ", "24h", "Menu", "Theo mùa", "Parking", "Có", "Kids", "OK"));

    String about = doc("Giới thiệu", team("Đầu bếp & team", "", c.team), quote(c.quote, c.quoteAuthor, c.quoteRole));

    return snapshot(
        pageEntry("home", "Trang chủ", "Trang chủ", true, false, 10, home),
        pageEntry("dat-ban", "Đặt bàn", "Đặt bàn", false, true, 20, booking),
        pageEntry("gioi-thieu", "Giới thiệu", "Giới thiệu", false, true, 30, about));
  }

  /** Café: compact 3-section — menu + gallery + contact. */
  static String cafeMenu(Copy c) {
    resetIds();
    String home =
        doc(
            "Trang chủ",
            hero(c.heroTitle, c.brand, c.heroDesc, "left", c.primaryCta, "#thuc-don"),
            gallery("Không gian quán", "2", 4),
            trust("Mở cửa", "T2–CN", "7h–22h", "Wifi", "Free", "Pet", "Friendly", "Takeaway", "Có"));

    String menu = doc("Thực đơn", products("Đồ uống & bánh", "", c.products), featureSplit("Hạt cà phê", c.splitTitle, c.splitBody, "right", "Order", "#lien-he"));

    String contact =
        doc(
            "Liên hệ",
            contactBlock("Quán", c.address, c.phone, c.email, c.hours),
            social("Follow", "Instagram", "#", "Facebook", "#"),
            footer(c.brand, c.footerBlurb, "© 2026 " + c.brand));

    return snapshot(
        pageEntry("home", "Trang chủ", "Trang chủ", true, false, 10, home),
        pageEntry("thuc-don", "Thực đơn", "Thực đơn", false, true, 20, menu),
        pageEntry("lien-he", "Liên hệ", "Liên hệ", false, true, 30, contact));
  }

  /** Corporate trust-first: stats + steps home, no pricing on services page. */
  static String corpTrust(Copy c) {
    resetIds();
    String home =
        doc(
            "Trang chủ",
            hero(c.heroTitle, c.brand, c.heroDesc, "center", "Nhận tư vấn", "/p/dich-vu"),
            stats(c.statLabels),
            steps("Quy trình", "", c.steps),
            logoCloud("Đối tác", c.logos),
            cta(c.midCtaTitle, c.midCtaDesc, "Liên hệ", "/p/lien-he"));

    String about =
        doc(
            "Giới thiệu",
            quote(c.quote, c.quoteAuthor, c.quoteRole),
            team("Lãnh đạo", "", c.team),
            timeline("Hành trình", c.timeline));

    String services =
        doc(
            "Dịch vụ",
            featureGrid("Hạng mục", c.featureIntro, "3", c.features),
            iconList("Cam kết chất lượng", c.includes),
            faq("FAQ", c.faq));

    String contact =
        doc(
            "Liên hệ",
            contactForm("Yêu cầu tư vấn", "Họ tên · công ty · nhu cầu."),
            contactBlock("Trụ sở", c.address, c.phone, c.email, c.hours));

    return snapshot(
        pageEntry("home", "Trang chủ", "Trang chủ", true, false, 10, home),
        pageEntry("gioi-thieu", "Giới thiệu", "Giới thiệu", false, false, 20, about),
        pageEntry("dich-vu", "Dịch vụ", "Dịch vụ", false, false, 30, services),
        pageEntry("lien-he", "Liên hệ", "Liên hệ", false, false, 40, contact));
  }

  /** Law firm: no pricing, authority layout. */
  static String lawProfessional(Copy c) {
    resetIds();
    String home =
        doc(
            "Trang chủ",
            hero(c.heroTitle, c.brand, c.heroDesc, "left", "Đặt lịch tư vấn", "/p/lien-he"),
            featureGrid("Lĩnh vực tư vấn", c.featureIntro, "2", c.features),
            timeline("Kinh nghiệm", c.timeline),
            quote(c.quote, c.quoteAuthor, c.quoteRole));

    String teamPage = doc("Đội ngũ", team("Luật sư", "", c.team), stats(c.statLabels));

    String services = doc("Dịch vụ", iconList("Quy trình làm việc", c.includes), faq("Câu hỏi pháp lý", c.faq));

    String contact =
        doc(
            "Liên hệ",
            contactBlock("Văn phòng", c.address, c.phone, c.email, c.hours),
            contactForm("Gửi yêu cầu bảo mật", "Nội dung sẽ được bảo mật."));

    return snapshot(
        pageEntry("home", "Trang chủ", "Trang chủ", true, false, 10, home),
        pageEntry("doi-ngu", "Đội ngũ", "Đội ngũ", false, false, 20, teamPage),
        pageEntry("dich-vu", "Dịch vụ", "Dịch vụ", false, false, 30, services),
        pageEntry("lien-he", "Liên hệ", "Liên hệ", false, false, 40, contact));
  }

  /** Designer portfolio: work-first gallery. */
  static String portfolioGallery(Copy c) {
    resetIds();
    String home =
        doc(
            "Trang chủ",
            gallery("Selected work", "3", 6),
            hero(c.heroTitle, c.brand, c.heroDesc, "left", "Xem dự án", "#du-an"),
            quote(c.quote, c.quoteAuthor, c.quoteRole));

    String work =
        doc(
            "Dự án",
            gallery("Case studies", "3", 9),
            featureSplit("Highlight project", c.splitTitle, c.splitBody, "right", "Chi tiết", "#lien-he"),
            steps("Quy trình hợp tác", "", c.steps));

    String contact =
        doc(
            "Liên hệ",
            contactForm("Brief dự án", "Mô tả ngắn timeline & budget."),
            social("Portfolio", "Behance", "#", "Dribbble", "#", "LinkedIn", "#"),
            footer(c.brand, c.footerBlurb, "© 2026 " + c.brand));

    return snapshot(
        pageEntry("home", "Trang chủ", "Trang chủ", true, false, 10, home),
        pageEntry("du-an", "Dự án", "Dự án", false, true, 20, work),
        pageEntry("lien-he", "Liên hệ", "Liên hệ", false, true, 30, contact));
  }

  /** Photo portfolio: gallery-dominant minimal text. */
  static String portfolioPhoto(Copy c) {
    resetIds();
    String home = doc("Trang chủ", gallery("Portfolio", "4", 12), quote(c.quote, c.quoteAuthor, c.quoteRole));

    String work = doc("Album", gallery("Albums", "3", 12), featureSplit("About shoot", c.splitTitle, c.splitBody, "left", "Book", "#lien-he"));

    String contact =
        doc(
            "Booking",
            contactForm("Đặt lịch chụp", "Ngày · địa điểm · concept."),
            contactBlock("Studio", c.address, c.phone, c.email, c.hours),
            social("Instagram", "Instagram", "#", "Pinterest", "#"));

    return snapshot(
        pageEntry("home", "Trang chủ", "Trang chủ", true, false, 10, home),
        pageEntry("album", "Album", "Album", false, true, 20, work),
        pageEntry("lien-he", "Booking", "Booking", false, true, 30, contact));
  }

  /** Creative agency: work + packages. */
  static String agencyCreative(Copy c) {
    resetIds();
    String home =
        doc(
            "Trang chủ",
            hero(c.heroTitle, c.brand, c.heroDesc, "left", "Xem case study", "#du-an"),
            logoCloud("Khách hàng", c.logos),
            featureSplit("Cách chúng tôi làm", c.splitTitle, c.splitBody, "right", "Brief", "#lien-he"),
            testimonials("Feedback", c.reviews));

    String work = doc("Dự án", gallery("Case studies", "3", 6), steps("Process", "", c.steps));

    String packages = doc("Gói dịch vụ", pricing("Bảng giá dự án", c.pricingIntro, c.plans), faq("FAQ", c.faq));

    String contact = doc("Liên hệ", contactForm("Brief", "Mô tả dự án."), social("Social", "Instagram", "#", "LinkedIn", "#"));

    return snapshot(
        pageEntry("home", "Trang chủ", "Trang chủ", true, false, 10, home),
        pageEntry("du-an", "Dự án", "Dự án", false, true, 20, work),
        pageEntry("goi-dich-vu", "Gói DV", "Gói DV", false, true, 30, packages),
        pageEntry("lien-he", "Liên hệ", "Liên hệ", false, true, 40, contact));
  }

  /** Conference: tickets + speakers + sponsors. */
  static String eventConference(Copy c) {
    resetIds();
    String home =
        doc(
            "Trang chủ",
            banner(c.promo, c.primaryCta, "#ve", "dark"),
            hero(c.heroTitle, c.brand, c.heroDesc, "center", c.primaryCta, "#ve"),
            pricing("Loại vé", c.pricingIntro, c.plans),
            timeline("Agenda", c.timeline));

    String speakers = doc("Diễn giả", team("Speakers", "", c.team), quote(c.quote, c.quoteAuthor, c.quoteRole));

    String sponsors =
        doc(
            "Nhà tài trợ",
            logoCloud("Sponsors", c.logos),
            faq("FAQ sự kiện", c.faq),
            contactForm("Đăng ký booth / sponsor", ""));

    return snapshot(
        pageEntry("home", "Trang chủ", "Trang chủ", true, false, 10, home),
        pageEntry("ve", "Vé", "Vé", false, true, 20, doc("Vé", pricing("Chọn vé", "", c.plans))),
        pageEntry("dien-gia", "Diễn giả", "Diễn giả", false, true, 30, speakers),
        pageEntry("tai-tro", "Tài trợ", "Tài trợ", false, true, 40, sponsors));
  }

  /** Wedding planner: emotional quote + packages. */
  static String eventWedding(Copy c) {
    resetIds();
    String home =
        doc(
            "Trang chủ",
            quote(c.quote, c.quoteAuthor, c.quoteRole),
            hero(c.heroTitle, c.brand, c.heroDesc, "center", "Đặt lịch tư vấn", "#goi-dich-vu"),
            gallery("Wedding mood", "3", 6));

    String packages =
        doc(
            "Gói dịch vụ",
            pricing("Gói trọn gói", c.pricingIntro, c.plans),
            steps("Quy trình ngày cưới", "", c.steps),
            testimonials("Cặp đôi nói gì", c.reviews));

    String contact = doc("Liên hệ", contactForm("Tư vấn miễn phí", "Ngày dự kiến · địa điểm · budget."), contactBlock("Studio", c.address, c.phone, c.email, c.hours));

    return snapshot(
        pageEntry("home", "Trang chủ", "Trang chủ", true, false, 10, home),
        pageEntry("goi-dich-vu", "Gói DV", "Gói DV", false, true, 20, packages),
        pageEntry("lien-he", "Liên hệ", "Liên hệ", false, true, 30, contact));
  }

  /** Nonprofit: impact stats + donate CTA. */
  static String nonprofit(Copy c) {
    resetIds();
    String home =
        doc(
            "Trang chủ",
            hero(c.heroTitle, c.brand, c.heroDesc, "center", c.primaryCta, "#quyen-gop"),
            stats(c.statLabels),
            iconList("Tại sao quyên góp", c.includes),
            cta("Mỗi đóng góp đều có ý nghĩa", c.midCtaDesc, c.primaryCta, "#quyen-gop"));

    String impact = doc("Tác động", timeline("Hành trình", c.timeline), testimonials("Câu chuyện", c.reviews));

    String donate =
        doc(
            "Quyên góp",
            pricing("Hình thức đóng góp", "Chọn mức phù hợp.", c.plans),
            contactForm("Liên hệ quỹ", "Đối tác · tình nguyện viên."));

    return snapshot(
        pageEntry("home", "Trang chủ", "Trang chủ", true, false, 10, home),
        pageEntry("tac-dong", "Tác động", "Tác động", false, true, 20, impact),
        pageEntry("quyen-gop", "Quyên góp", "Quyên góp", false, true, 30, donate));
  }

  /** Realtor: listings as product cards. */
  static String realEstateListings(Copy c) {
    resetIds();
    String home =
        doc(
            "Trang chủ",
            hero(c.heroTitle, c.brand, c.heroDesc, "left", c.primaryCta, "#bat-dong-san"),
            products("BĐS nổi bật", "Cập nhật listing trong Builder.", c.products),
            featureSplit("Vì sao chọn môi giới", c.splitTitle, c.splitBody, "right", "Inbox", "#lien-he"),
            trust("Uy tín", "Giao dịch", "200+", "Khu vực", "Q.7", "Phản hồi", "24h", "Pháp lý", "Hỗ trợ"));

    String listings = doc("Bất động sản", products("Danh sách", "", c.products), gallery("Hình thực tế", "2", 6), faq("FAQ mua bán", c.faq));

    String contact = doc("Liên hệ", contactForm("Yêu cầu xem nhà", ""), contactBlock("Văn phòng", c.address, c.phone, c.email, c.hours));

    return snapshot(
        pageEntry("home", "Trang chủ", "Trang chủ", true, false, 10, home),
        pageEntry("bat-dong-san", "BĐS", "BĐS", false, true, 20, listings),
        pageEntry("lien-he", "Liên hệ", "Liên hệ", false, true, 30, contact));
  }

  /** Spa: service menu (pricing) + gallery ambiance. */
  static String spaMenu(Copy c) {
    resetIds();
    String home =
        doc(
            "Trang chủ",
            hero(c.heroTitle, c.brand, c.heroDesc, "center", "Đặt lịch", "#dich-vu"),
            pricing("Bảng dịch vụ", c.pricingIntro, c.plans),
            gallery("Không gian spa", "3", 6),
            trust("Cam kết", "Sản phẩm", "Organic", "KTV", "Certified", "Riêng tư", "100%", "Đặt lịch", "Online"));

    String booking =
        doc(
            "Đặt lịch",
            contactForm("Đặt lịch hẹn", "Chọn dịch vụ · ngày giờ."),
            contactBlock("Spa", c.address, c.phone, c.email, c.hours),
            testimonials("Khách hàng", c.reviews));

    return snapshot(
        pageEntry("home", "Trang chủ", "Trang chủ", true, false, 10, home),
        pageEntry("dich-vu", "Dịch vụ", "Dịch vụ", false, true, 20, doc("Dịch vụ", pricing("Chi tiết", "", c.plans), gallery("Phòng trị liệu", "2", 4))),
        pageEntry("dat-lich", "Đặt lịch", "Đặt lịch", false, true, 30, booking));
  }

  /** Gym: membership pricing on home + schedule steps. */
  static String gymMembership(Copy c) {
    resetIds();
    String home =
        doc(
            "Trang chủ",
            banner(c.promo, "Dùng thử", "#goi-tap", "brand"),
            hero(c.heroTitle, c.brand, c.heroDesc, "left", "Xem gói", "#goi-tap"),
            stats(c.statLabels),
            pricing("Gói tập", c.pricingIntro, c.plans),
            testimonials("Hội viên", c.reviews));

    String schedule = doc("Lịch tập", steps("Bắt đầu", "", c.steps), iconList("Tiện ích phòng tập", c.includes), faq("FAQ", c.faq));

    String contact = doc("Liên hệ", contactForm("Đăng ký tập thử", ""), contactBlock("Phòng gym", c.address, c.phone, c.email, c.hours));

    return snapshot(
        pageEntry("home", "Trang chủ", "Trang chủ", true, false, 10, home),
        pageEntry("goi-tap", "Gói tập", "Gói tập", false, true, 20, doc("Gói tập", pricing("Membership", "", c.plans))),
        pageEntry("lich-tap", "Lịch tập", "Lịch tập", false, true, 30, schedule),
        pageEntry("lien-he", "Liên hệ", "Liên hệ", false, true, 40, contact));
  }

  /** Online course: curriculum + pricing sections. */
  static String courseOnline(Copy c) {
    resetIds();
    String home =
        doc(
            "Trang chủ",
            hero(c.heroTitle, c.brand, c.heroDesc, "center", "Xem chương trình", "#chuong-trinh"),
            featureGrid("Bạn học được gì", c.featureIntro, "3", c.features),
            steps("Lộ trình học", "", c.steps),
            testimonials("Học viên", c.reviews));

    String curriculum = doc("Chương trình", iconList("Nội dung khóa", c.includes), featureSplit("Mentor", c.splitTitle, c.splitBody, "left", "Enroll", "#hoc-phi"));

    String tuition = doc("Học phí", pricing("Chọn hình thức học", c.pricingIntro, c.plans), faq("FAQ khóa học", c.faq));

    String contact = doc("Liên hệ", contactForm("Tư vấn lộ trình", ""), newsletter("Nhận syllabus PDF", ""));

    return snapshot(
        pageEntry("home", "Trang chủ", "Trang chủ", true, false, 10, home),
        pageEntry("chuong-trinh", "Chương trình", "Chương trình", false, true, 20, curriculum),
        pageEntry("hoc-phi", "Học phí", "Học phí", false, true, 30, tuition),
        pageEntry("lien-he", "Liên hệ", "Liên hệ", false, true, 40, contact));
  }

  /** Hotel: rooms as products + gallery. */
  static String hotelResort(Copy c) {
    resetIds();
    String home =
        doc(
            "Trang chủ",
            hero(c.heroTitle, c.brand, c.heroDesc, "center", "Đặt phòng", "/p/phong"),
            gallery("Không gian", "3", 6),
            featureGrid("Tiện ích", c.featureIntro, "3", c.features),
            testimonials("Khách lưu trú", c.reviews));

    String rooms =
        doc(
            "Phòng",
            products("Loại phòng", "Deluxe · Suite · Family", c.products),
            pricing("Gói ưu đãi", c.pricingIntro, c.plans),
            iconList("Bao gồm", c.includes));

    String contact =
        doc(
            "Liên hệ",
            contactForm("Đặt phòng / sự kiện", ""),
            contactBlock("Khách sạn", c.address, c.phone, c.email, c.hours),
            footer(c.brand, c.footerBlurb, "© 2026 " + c.brand));

    return snapshot(
        pageEntry("home", "Trang chủ", "Trang chủ", true, false, 10, home),
        pageEntry("phong", "Phòng", "Phòng", false, false, 20, rooms),
        pageEntry("lien-he", "Liên hệ", "Liên hệ", false, false, 30, contact));
  }

  /** Travel: tour packages as pricing + destination gallery. */
  static String travelTours(Copy c) {
    resetIds();
    String home =
        doc(
            "Trang chủ",
            hero(c.heroTitle, c.brand, c.heroDesc, "center", "Xem tour", "#tour"),
            pricing("Tour nổi bật", c.pricingIntro, c.plans),
            gallery("Điểm đến", "3", 9),
            steps("Cách đặt tour", "", c.steps));

    String tours =
        doc(
            "Tour",
            pricing("Lịch trình chi tiết", "Chọn tour phù hợp.", c.plans),
            featureSplit("Trải nghiệm", c.splitTitle, c.splitBody, "right", "Đặt ngay", "#lien-he"),
            testimonials("Khách đi tour", c.reviews));

    String contact = doc("Liên hệ", contactForm("Tư vấn tour riêng", ""), contactBlock("Văn phòng", c.address, c.phone, c.email, c.hours));

    return snapshot(
        pageEntry("home", "Trang chủ", "Trang chủ", true, false, 10, home),
        pageEntry("tour", "Tour", "Tour", false, true, 20, tours),
        pageEntry("lien-he", "Liên hệ", "Liên hệ", false, true, 30, contact));
  }

  /** Auto dealer: showroom split + specs list + finance. */
  static String autoShowroom(Copy c) {
    resetIds();
    String home =
        doc(
            "Trang chủ",
            featureSplit("Showroom", c.splitTitle, c.splitBody, "left", "Xem xe", "#xe"),
            products("Xe đang bán", "", c.products),
            trust("Cam kết", "Kiểm định", "Full", "Bảo hành", "12 tháng", "Trả góp", "Có", "Đổi xe", "Hỗ trợ"));

    String inventory = doc("Xe", products("Tồn kho", "", c.products), gallery("Hình xe", "3", 6), iconList("Thông số & giấy tờ", c.includes));

    String finance = doc("Trả góp", pricing("Gói tài chính", c.pricingIntro, c.plans), faq("FAQ mua xe", c.faq));

    String contact = doc("Liên hệ", contactForm("Đặt lịch lái thử", ""), contactBlock("Showroom", c.address, c.phone, c.email, c.hours));

    return snapshot(
        pageEntry("home", "Trang chủ", "Trang chủ", true, false, 10, home),
        pageEntry("xe", "Xe", "Xe", false, true, 20, inventory),
        pageEntry("tra-gop", "Trả góp", "Trả góp", false, true, 30, finance),
        pageEntry("lien-he", "Liên hệ", "Liên hệ", false, true, 40, contact));
  }

  /** Clinic: appointment-first, services icon list. */
  static String clinicBooking(Copy c) {
    resetIds();
    String home =
        doc(
            "Trang chủ",
            hero(c.heroTitle, c.brand, c.heroDesc, "center", c.primaryCta, "/p/dat-lich"),
            trust("An tâm", "Bác sĩ", "Chuyên khoa", "Thiết bị", "Hiện đại", "BHYT", "Có", "Đặt lịch", "Online"),
            featureGrid("Dịch vụ", c.featureIntro, "3", c.features),
            steps("Quy trình khám", "", c.steps));

    String services = doc("Dịch vụ", iconList("Hạng mục khám", c.includes), faq("Câu hỏi sức khỏe", c.faq));

    String booking =
        doc(
            "Đặt lịch",
            contactForm("Đặt lịch khám", "Họ tên · SĐT · triệu chứng."),
            contactBlock("Phòng khám", c.address, c.phone, c.email, c.hours));

    return snapshot(
        pageEntry("home", "Trang chủ", "Trang chủ", true, false, 10, home),
        pageEntry("dich-vu", "Dịch vụ", "Dịch vụ", false, false, 20, services),
        pageEntry("dat-lich", "Đặt lịch", "Đặt lịch", false, false, 30, booking));
  }

  /** Coach: programs + personal story. */
  static String coachPersonal(Copy c) {
    resetIds();
    String home =
        doc(
            "Trang chủ",
            quote(c.quote, c.quoteAuthor, c.quoteRole),
            hero(c.heroTitle, c.brand, c.heroDesc, "left", "Đặt buổi discovery", "#chuong-trinh"),
            steps("Cách coaching hoạt động", "", c.steps));

    String programs = doc("Chương trình", pricing("Gói coaching", c.pricingIntro, c.plans), iconList("Sau coaching bạn có", c.includes), testimonials("Khách hàng", c.reviews));

    String about = doc("Về coach", timeline("Hành trình", c.timeline), team(c.brand, "", c.team));

    String contact = doc("Liên hệ", contactForm("Book discovery call", ""), social("LinkedIn", "LinkedIn", "#"));

    return snapshot(
        pageEntry("home", "Trang chủ", "Trang chủ", true, false, 10, home),
        pageEntry("chuong-trinh", "Chương trình", "Chương trình", false, true, 20, programs),
        pageEntry("ve-toi", "Về tôi", "Về tôi", false, true, 30, about),
        pageEntry("lien-he", "Liên hệ", "Liên hệ", false, true, 40, contact));
  }

  /** DevTools: docs-style steps + API logos. */
  static String devtoolsDocs(Copy c) {
    resetIds();
    String home =
        doc(
            "Trang chủ",
            hero(c.heroTitle, c.brand, c.heroDesc, "left", "Đọc docs", "#tich-hop"),
            logoCloud("Works with", c.logos),
            iconList("API surface", c.includes),
            featureSplit("Quickstart", c.splitTitle, c.splitBody, "right", "Get API key", "#lien-he"));

    String integrate = doc("Tích hợp", steps("Integration guide", "", c.steps), featureGrid("SDK & tools", c.featureIntro, "3", c.features));

    String pricing = doc("Pricing", pricing("Usage-based", c.pricingIntro, c.plans), faq("Developer FAQ", c.faq));

    String contact = doc("Liên hệ", contactForm("Enterprise / support", ""), social("GitHub", "GitHub", "#", "Discord", "#"));

    return snapshot(
        pageEntry("home", "Trang chủ", "Trang chủ", true, false, 10, home),
        pageEntry("tich-hop", "Tích hợp", "Tích hợp", false, true, 20, integrate),
        pageEntry("bang-gia", "Bảng giá", "Bảng giá", false, true, 30, pricing),
        pageEntry("lien-he", "Liên hệ", "Liên hệ", false, true, 40, contact));
  }

  /** Magazine: editorial headings + article stubs. */
  static String magazineEditorial(Copy c) {
    resetIds();
    String home =
        doc(
            "Trang chủ",
            heading(c.brand, "h1"),
            text(c.heroDesc),
            quote(c.quote, c.quoteAuthor, c.quoteRole),
            gallery("Ảnh bìa số mới", "3", 3));

    String articles =
        doc(
            "Bài viết",
            heading("Tiêu đề bài 1", "h2"),
            text("Lead paragraph — thay nội dung bài viết thật."),
            heading("Tiêu đề bài 2", "h2"),
            text("Lead paragraph — thêm block TextBox hoặc ảnh trong Builder."),
            heading("Tiêu đề bài 3", "h2"),
            text("Lead paragraph — layout editorial nhiều chữ."));

    String subscribe =
        doc(
            "Đăng ký",
            newsletter("Nhận số mới", "Bản tin hàng tuần."),
            social("Follow", "Substack", "#", "Facebook", "#"),
            footer(c.brand, c.footerBlurb, "© 2026 " + c.brand));

    return snapshot(
        pageEntry("home", "Trang chủ", "Trang chủ", true, false, 10, home),
        pageEntry("bai-viet", "Bài viết", "Bài viết", false, true, 20, articles),
        pageEntry("dang-ky", "Đăng ký", "Đăng ký", false, true, 30, subscribe));
  }
}
