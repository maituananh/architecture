// Bìa sách, dùng cho trang đầu của PDF và ảnh bìa của EPUB.
//
// Ba hình là ba kiến trúc. Lõi màu xanh lá giống hệt nhau: nghiệp vụ chỉ có một, kiến trúc là cách xếp mọi thứ
// quanh nó. Cùng màu với các sơ đồ trong sách.

#let ink = rgb("#16283a")
#let blue = rgb("#4a78b0")
#let green = rgb("#2f7d4f")
#let core-size = 1.1cm
#let rings = (rgb("#dbe7f5"), rgb("#c3d7ee"), rgb("#a9c5e6"))

#let core = circle(radius: core-size / 2, fill: rgb("#bfe3c8"), stroke: 1.4pt + green)

// Các vòng tròn đồng tâm.
#let clean = box(width: 4.6cm, height: 4.6cm, {
  for (i, fill) in rings.enumerate() {
    place(center + horizon, circle(radius: 2.3cm - i * 0.55cm, fill: fill, stroke: 0.8pt + blue))
  }
  place(center + horizon, core)
})

// Lục giác, mỗi cạnh một cổng cắm.
#let hexagonal = box(width: 4.6cm, height: 4.6cm, {
  let port(angle) = place(center + horizon, dx: 2.02cm * calc.cos(angle), dy: 2.02cm * calc.sin(angle),
    rotate(angle, rect(width: 0.62cm, height: 0.42cm, radius: 1.5pt, fill: white, stroke: 0.8pt + blue)))
  place(center + horizon, polygon.regular(size: 4.1cm, vertices: 6, fill: rings.at(1), stroke: 0.8pt + blue))
  for i in range(6) { port(30deg + i * 60deg) }
  place(center + horizon, core)
})

// Các lớp củ hành, chung một gốc ở dưới.
#let onion = box(width: 4.6cm, height: 4.6cm, {
  for (i, fill) in rings.enumerate() {
    let size = 4.6cm - i * 1.05cm
    place(center + bottom, dy: -i * 0.24cm, ellipse(width: size, height: size, fill: fill, stroke: 0.8pt + blue))
  }
  place(center + bottom, dy: -0.95cm, core)
})

#let labelled(shape, name) = stack(dir: ttb, spacing: 0.7cm, shape, text(size: 13pt, fill: ink, name))

#let cover(title, subtitle, author) = page(
  paper: "a4", margin: (x: 2.2cm, top: 4.2cm, bottom: 2.6cm), fill: rgb("#f6f9fc"), header: none, footer: none, {
    set text(font: "Noto Serif", fill: ink, lang: "en", hyphenate: false)
    set par(justify: false, leading: 0.5em)
    text(size: 44pt, weight: "bold", title)
    v(0.1cm)
    text(size: 21pt, fill: blue.darken(15%), subtitle)
    v(1fr)
    align(center, grid(columns: 3, column-gutter: 1.1cm,
      labelled(clean, "Clean"), labelled(hexagonal, "Hexagonal"), labelled(onion, "Onion")))
    v(1.5fr)
    line(length: 2.4cm, stroke: 2pt + green)
    v(0.2cm)
    text(size: 16pt, author)
  },
)
