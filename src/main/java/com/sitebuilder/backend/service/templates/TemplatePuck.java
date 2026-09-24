package com.sitebuilder.backend.service.templates;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/** Builds valid Puck JSON snapshots for site templates. */
public final class TemplatePuck {

  private TemplatePuck() {}

  private static final AtomicInteger SEQ = new AtomicInteger(1);

  public static String esc(String s) {
    if (s == null) return "";
    return s.replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", "\\n")
        .replace("\r", "")
        .replace("\t", " ");
  }

  private static String id(String prefix) {
    return prefix + "-" + SEQ.getAndIncrement();
  }

  public static String doc(String title, String... blocks) {
    StringBuilder content = new StringBuilder();
    for (int i = 0; i < blocks.length; i++) {
      if (i > 0) content.append(',');
      content.append(blocks[i]);
    }
    return "{\"root\":{\"props\":{\"title\":\""
        + esc(title)
        + "\"}},\"content\":["
        + content
        + "]}";
  }

  public static String banner(String text, String cta, String href, String tone) {
    return "{\"type\":\"Banner\",\"props\":{\"id\":\""
        + id("banner")
        + "\",\"text\":\""
        + esc(text)
        + "\",\"ctaLabel\":\""
        + esc(cta)
        + "\",\"ctaHref\":\""
        + esc(href)
        + "\",\"tone\":\""
        + esc(tone)
        + "\",\"padding\":\"12px\"}}";
  }

  public static String hero(
      String title, String subtitle, String desc, String align, String cta, String href) {
    return "{\"type\":\"Hero\",\"props\":{\"id\":\""
        + id("hero")
        + "\",\"title\":\""
        + esc(title)
        + "\",\"subtitle\":\""
        + esc(subtitle)
        + "\",\"description\":\""
        + esc(desc)
        + "\",\"align\":\""
        + esc(align)
        + "\",\"ctaLabel\":\""
        + esc(cta)
        + "\",\"ctaHref\":\""
        + esc(href)
        + "\",\"imageUrl\":\"\",\"padding\":\"88px\"}}";
  }

  public static String stats(String... labelValuePairs) {
    StringBuilder items = new StringBuilder();
    for (int i = 0; i + 1 < labelValuePairs.length; i += 2) {
      if (i > 0) items.append(',');
      items
          .append("{\"label\":\"")
          .append(esc(labelValuePairs[i]))
          .append("\",\"value\":\"")
          .append(esc(labelValuePairs[i + 1]))
          .append("\"}");
    }
    return "{\"type\":\"Stats\",\"props\":{\"id\":\""
        + id("stats")
        + "\",\"items\":["
        + items
        + "],\"padding\":\"40px\"}}";
  }

  public static String featureGrid(String title, String subtitle, String columns, String... triples) {
    StringBuilder items = new StringBuilder();
    for (int i = 0; i + 2 < triples.length; i += 3) {
      if (i > 0) items.append(',');
      items
          .append("{\"icon\":\"")
          .append(esc(triples[i]))
          .append("\",\"title\":\"")
          .append(esc(triples[i + 1]))
          .append("\",\"description\":\"")
          .append(esc(triples[i + 2]))
          .append("\"}");
    }
    return "{\"type\":\"FeatureGrid\",\"props\":{\"id\":\""
        + id("fg")
        + "\",\"title\":\""
        + esc(title)
        + "\",\"subtitle\":\""
        + esc(subtitle)
        + "\",\"items\":["
        + items
        + "],\"columns\":\""
        + esc(columns)
        + "\",\"padding\":\"64px\"}}";
  }

  public static String featureSplit(
      String eyebrow, String title, String body, String side, String cta, String href) {
    return "{\"type\":\"FeatureSplit\",\"props\":{\"id\":\""
        + id("fs")
        + "\",\"eyebrow\":\""
        + esc(eyebrow)
        + "\",\"title\":\""
        + esc(title)
        + "\",\"body\":\""
        + esc(body)
        + "\",\"imageUrl\":\"\",\"imageSide\":\""
        + esc(side)
        + "\",\"ctaLabel\":\""
        + esc(cta)
        + "\",\"ctaHref\":\""
        + esc(href)
        + "\",\"padding\":\"64px\"}}";
  }

  public static String logoCloud(String title, String... names) {
    StringBuilder logos = new StringBuilder();
    for (int i = 0; i < names.length; i++) {
      if (i > 0) logos.append(',');
      logos.append("{\"name\":\"").append(esc(names[i])).append("\",\"imageUrl\":\"\"}");
    }
    return "{\"type\":\"LogoCloud\",\"props\":{\"id\":\""
        + id("logos")
        + "\",\"title\":\""
        + esc(title)
        + "\",\"logos\":["
        + logos
        + "],\"padding\":\"48px\"}}";
  }

  public static String testimonials(String title, String... quad) {
    // name, role, quote (repeat)
    StringBuilder items = new StringBuilder();
    for (int i = 0; i + 2 < quad.length; i += 3) {
      if (i > 0) items.append(',');
      items
          .append("{\"quote\":\"")
          .append(esc(quad[i + 2]))
          .append("\",\"name\":\"")
          .append(esc(quad[i]))
          .append("\",\"role\":\"")
          .append(esc(quad[i + 1]))
          .append("\",\"avatarUrl\":\"\"}");
    }
    return "{\"type\":\"Testimonials\",\"props\":{\"id\":\""
        + id("tm")
        + "\",\"title\":\""
        + esc(title)
        + "\",\"items\":["
        + items
        + "],\"padding\":\"64px\"}}";
  }

  public static String pricing(String title, String subtitle, Plan... plans) {
    StringBuilder items = new StringBuilder();
    for (int i = 0; i < plans.length; i++) {
      if (i > 0) items.append(',');
      Plan p = plans[i];
      items
          .append("{\"name\":\"")
          .append(esc(p.name))
          .append("\",\"price\":\"")
          .append(esc(p.price))
          .append("\",\"period\":\"")
          .append(esc(p.period))
          .append("\",\"description\":\"")
          .append(esc(p.description))
          .append("\",\"features\":\"")
          .append(esc(p.features))
          .append("\",\"ctaLabel\":\"")
          .append(esc(p.cta))
          .append("\",\"ctaHref\":\"")
          .append(esc(p.href))
          .append("\",\"highlighted\":\"")
          .append(p.highlight ? "yes" : "no")
          .append("\"}");
    }
    return "{\"type\":\"Pricing\",\"props\":{\"id\":\""
        + id("price")
        + "\",\"title\":\""
        + esc(title)
        + "\",\"subtitle\":\""
        + esc(subtitle)
        + "\",\"plans\":["
        + items
        + "],\"padding\":\"64px\"}}";
  }

  public static String faq(String title, String... qa) {
    StringBuilder items = new StringBuilder();
    for (int i = 0; i + 1 < qa.length; i += 2) {
      if (i > 0) items.append(',');
      items
          .append("{\"question\":\"")
          .append(esc(qa[i]))
          .append("\",\"answer\":\"")
          .append(esc(qa[i + 1]))
          .append("\"}");
    }
    return "{\"type\":\"FAQ\",\"props\":{\"id\":\""
        + id("faq")
        + "\",\"title\":\""
        + esc(title)
        + "\",\"items\":["
        + items
        + "],\"padding\":\"64px\"}}";
  }

  public static String steps(String title, String subtitle, String... pairs) {
    StringBuilder items = new StringBuilder();
    for (int i = 0; i + 1 < pairs.length; i += 2) {
      if (i > 0) items.append(',');
      items
          .append("{\"title\":\"")
          .append(esc(pairs[i]))
          .append("\",\"description\":\"")
          .append(esc(pairs[i + 1]))
          .append("\"}");
    }
    return "{\"type\":\"Steps\",\"props\":{\"id\":\""
        + id("steps")
        + "\",\"title\":\""
        + esc(title)
        + "\",\"subtitle\":\""
        + esc(subtitle)
        + "\",\"items\":["
        + items
        + "],\"padding\":\"64px\"}}";
  }

  public static String team(String title, String subtitle, String... triples) {
    StringBuilder items = new StringBuilder();
    for (int i = 0; i + 2 < triples.length; i += 3) {
      if (i > 0) items.append(',');
      items
          .append("{\"name\":\"")
          .append(esc(triples[i]))
          .append("\",\"role\":\"")
          .append(esc(triples[i + 1]))
          .append("\",\"bio\":\"")
          .append(esc(triples[i + 2]))
          .append("\",\"imageUrl\":\"\"}");
    }
    return "{\"type\":\"Team\",\"props\":{\"id\":\""
        + id("team")
        + "\",\"title\":\""
        + esc(title)
        + "\",\"subtitle\":\""
        + esc(subtitle)
        + "\",\"members\":["
        + items
        + "],\"padding\":\"64px\"}}";
  }

  public static String products(String title, String subtitle, Product... products) {
    StringBuilder items = new StringBuilder();
    for (int i = 0; i < products.length; i++) {
      if (i > 0) items.append(',');
      Product p = products[i];
      items
          .append("{\"name\":\"")
          .append(esc(p.name))
          .append("\",\"price\":\"")
          .append(esc(p.price))
          .append("\",\"description\":\"")
          .append(esc(p.description))
          .append("\",\"imageUrl\":\"\",\"href\":\"")
          .append(esc(p.href))
          .append("\"}");
    }
    return "{\"type\":\"ProductCards\",\"props\":{\"id\":\""
        + id("prod")
        + "\",\"title\":\""
        + esc(title)
        + "\",\"subtitle\":\""
        + esc(subtitle)
        + "\",\"products\":["
        + items
        + "],\"padding\":\"64px\"}}";
  }

  public static String gallery(String title, String columns, int count) {
    StringBuilder images = new StringBuilder();
    for (int i = 0; i < count; i++) {
      if (i > 0) images.append(',');
      images
          .append("{\"url\":\"\",\"alt\":\"Ảnh ")
          .append(i + 1)
          .append("\",\"caption\":\"\"}");
    }
    return "{\"type\":\"Gallery\",\"props\":{\"id\":\""
        + id("gal")
        + "\",\"title\":\""
        + esc(title)
        + "\",\"images\":["
        + images
        + "],\"columns\":\""
        + esc(columns)
        + "\",\"padding\":\"48px\"}}";
  }

  public static String timeline(String title, String... triples) {
    StringBuilder items = new StringBuilder();
    for (int i = 0; i + 2 < triples.length; i += 3) {
      if (i > 0) items.append(',');
      items
          .append("{\"year\":\"")
          .append(esc(triples[i]))
          .append("\",\"title\":\"")
          .append(esc(triples[i + 1]))
          .append("\",\"description\":\"")
          .append(esc(triples[i + 2]))
          .append("\"}");
    }
    return "{\"type\":\"Timeline\",\"props\":{\"id\":\""
        + id("tl")
        + "\",\"title\":\""
        + esc(title)
        + "\",\"items\":["
        + items
        + "],\"padding\":\"64px\"}}";
  }

  public static String iconList(String title, String... texts) {
    StringBuilder items = new StringBuilder();
    for (int i = 0; i < texts.length; i++) {
      if (i > 0) items.append(',');
      items.append("{\"text\":\"").append(esc(texts[i])).append("\"}");
    }
    return "{\"type\":\"IconList\",\"props\":{\"id\":\""
        + id("list")
        + "\",\"title\":\""
        + esc(title)
        + "\",\"items\":["
        + items
        + "],\"padding\":\"48px\"}}";
  }

  public static String trust(String title, String... pairs) {
    StringBuilder items = new StringBuilder();
    for (int i = 0; i + 1 < pairs.length; i += 2) {
      if (i > 0) items.append(',');
      items
          .append("{\"label\":\"")
          .append(esc(pairs[i]))
          .append("\",\"value\":\"")
          .append(esc(pairs[i + 1]))
          .append("\"}");
    }
    return "{\"type\":\"TrustBadges\",\"props\":{\"id\":\""
        + id("trust")
        + "\",\"title\":\""
        + esc(title)
        + "\",\"items\":["
        + items
        + "],\"padding\":\"32px\"}}";
  }

  public static String contactBlock(
      String title, String address, String phone, String email, String hours) {
    return "{\"type\":\"ContactBlock\",\"props\":{\"id\":\""
        + id("contact")
        + "\",\"title\":\""
        + esc(title)
        + "\",\"address\":\""
        + esc(address)
        + "\",\"phone\":\""
        + esc(phone)
        + "\",\"email\":\""
        + esc(email)
        + "\",\"hours\":\""
        + esc(hours)
        + "\",\"mapUrl\":\"\",\"padding\":\"64px\"}}";
  }

  public static String contactForm(String title, String desc) {
    return "{\"type\":\"ContactForm\",\"props\":{\"id\":\""
        + id("cform")
        + "\",\"title\":\""
        + esc(title)
        + "\",\"description\":\""
        + esc(desc)
        + "\",\"nameLabel\":\"Họ tên\",\"emailLabel\":\"Email\",\"messageLabel\":\"Nội dung\",\"submitLabel\":\"Gửi yêu cầu\",\"padding\":\"48px\"}}";
  }

  public static String newsletter(String title, String desc) {
    return "{\"type\":\"Newsletter\",\"props\":{\"id\":\""
        + id("news")
        + "\",\"title\":\""
        + esc(title)
        + "\",\"description\":\""
        + esc(desc)
        + "\",\"placeholder\":\"Email của bạn\",\"buttonLabel\":\"Đăng ký\",\"padding\":\"48px\"}}";
  }

  public static String quote(String q, String author, String role) {
    return "{\"type\":\"Quote\",\"props\":{\"id\":\""
        + id("quote")
        + "\",\"quote\":\""
        + esc(q)
        + "\",\"author\":\""
        + esc(author)
        + "\",\"role\":\""
        + esc(role)
        + "\",\"padding\":\"56px\"}}";
  }

  public static String cta(String title, String desc, String label, String href) {
    return "{\"type\":\"CTA\",\"props\":{\"id\":\""
        + id("cta")
        + "\",\"title\":\""
        + esc(title)
        + "\",\"description\":\""
        + esc(desc)
        + "\",\"buttonLabel\":\""
        + esc(label)
        + "\",\"buttonHref\":\""
        + esc(href)
        + "\",\"padding\":\"56px\"}}";
  }

  public static String footer(String brand, String blurb, String copyright) {
    return "{\"type\":\"FooterSimple\",\"props\":{\"id\":\""
        + id("foot")
        + "\",\"brand\":\""
        + esc(brand)
        + "\",\"blurb\":\""
        + esc(blurb)
        + "\",\"links\":[{\"label\":\"Trang chủ\",\"href\":\"#\"},{\"label\":\"Liên hệ\",\"href\":\"#lien-he\"},{\"label\":\"Chính sách\",\"href\":\"#\"}],\"copyright\":\""
        + esc(copyright)
        + "\",\"padding\":\"48px\"}}";
  }

  public static String social(String title, String... labelHref) {
    StringBuilder links = new StringBuilder();
    for (int i = 0; i + 1 < labelHref.length; i += 2) {
      if (i > 0) links.append(',');
      links
          .append("{\"label\":\"")
          .append(esc(labelHref[i]))
          .append("\",\"href\":\"")
          .append(esc(labelHref[i + 1]))
          .append("\"}");
    }
    return "{\"type\":\"SocialLinks\",\"props\":{\"id\":\""
        + id("social")
        + "\",\"title\":\""
        + esc(title)
        + "\",\"links\":["
        + links
        + "],\"padding\":\"32px\"}}";
  }

  public static String heading(String text, String level) {
    return "{\"type\":\"Heading\",\"props\":{\"id\":\""
        + id("h")
        + "\",\"text\":\""
        + esc(text)
        + "\",\"level\":\""
        + esc(level)
        + "\",\"align\":\"left\",\"padding\":\"32px\"}}";
  }

  public static String text(String text) {
    return "{\"type\":\"Text\",\"props\":{\"id\":\""
        + id("txt")
        + "\",\"text\":\""
        + esc(text)
        + "\",\"size\":\"m\",\"align\":\"left\",\"padding\":\"8px\"}}";
  }

  public static String prosCons(
      String title, String prosTitle, String consTitle, String[] pros, String[] cons) {
    StringBuilder prosItems = new StringBuilder();
    for (int i = 0; i < pros.length; i++) {
      if (i > 0) prosItems.append(',');
      prosItems.append("{\"text\":\"").append(esc(pros[i])).append("\"}");
    }
    StringBuilder consItems = new StringBuilder();
    for (int i = 0; i < cons.length; i++) {
      if (i > 0) consItems.append(',');
      consItems.append("{\"text\":\"").append(esc(cons[i])).append("\"}");
    }
    return "{\"type\":\"ProsCons\",\"props\":{\"id\":\""
        + id("pc")
        + "\",\"title\":\""
        + esc(title)
        + "\",\"prosTitle\":\""
        + esc(prosTitle)
        + "\",\"consTitle\":\""
        + esc(consTitle)
        + "\",\"pros\":["
        + prosItems
        + "],\"cons\":["
        + consItems
        + "],\"padding\":\"48px\"}}";
  }

  public static String pageEntry(
      String slug,
      String title,
      String menu,
      boolean home,
      boolean homeSection,
      int sort,
      String dataJson) {
    return "{\"slug\":\""
        + esc(slug)
        + "\",\"title\":\""
        + esc(title)
        + "\",\"menuLabel\":\""
        + esc(menu)
        + "\",\"enabled\":true,\"showInNav\":true,\"sortOrder\":"
        + sort
        + ",\"isHome\":"
        + home
        + ",\"isHomeSection\":"
        + homeSection
        + ",\"isSection\":false,\"data\":"
        + dataJson
        + "}";
  }

  public static String snapshot(String... pageEntries) {
    StringBuilder sb = new StringBuilder("[");
    for (int i = 0; i < pageEntries.length; i++) {
      if (i > 0) sb.append(',');
      sb.append(pageEntries[i]);
    }
    return sb.append(']').toString();
  }

  public record Plan(
      String name,
      String price,
      String period,
      String description,
      String features,
      String cta,
      String href,
      boolean highlight) {}

  public record Product(String name, String price, String description, String href) {}

  /** Reset id sequence between templates for stable-ish ids. */
  public static void resetIds() {
    SEQ.set(1);
  }

  public static List<String> listOf(String... items) {
    List<String> out = new ArrayList<>();
    for (String i : items) out.add(i);
    return out;
  }
}
