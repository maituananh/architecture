// Bìa sách bài tập, dùng cho trang đầu của PDF và ảnh bìa của EPUB.
//
// Ba mươi ô là ba mươi bài, mỗi hàng một chặng, màu đậm dần: làm từ trên xuống thì khó dần. Khổ giấy, font và màu giống
// bìa cuốn "Kiến trúc phần mềm" (cover.typ), để nhìn là biết hai cuốn đi cùng nhau.

#let ink = rgb("#16283a")
#let blue = rgb("#4a78b0")
#let green = rgb("#2f7d4f")

#let stages = (6, 7, 7, 6, 4)            // số bài của từng chặng
#let fills = (rgb("#eef7ef"), rgb("#cfe9d5"), rgb("#9fd3a8"), rgb("#5fa777"), rgb("#1f6b3a"))

#let exercise(number, stage) = box(width: 1.9cm, height: 1.5cm, radius: 4pt, fill: fills.at(stage), stroke: 1pt + green,
  align(center + horizon, text(size: 17pt, weight: "bold", fill: if stage < 3 { ink } else { white }, str(number))))

#let board = stack(dir: ttb, spacing: 0.35cm, ..stages.enumerate().map(((stage, count)) => {
  let before = stages.slice(0, stage).sum(default: 0)
  stack(dir: ltr, spacing: 0.35cm, ..range(count).map(i => exercise(before + i + 1, stage)))
}))

#let cover(title, subtitle, author) = page(
  paper: "a4", margin: (x: 2.2cm, top: 4.2cm, bottom: 2.6cm), fill: rgb("#f6f9fc"), header: none, footer: none, {
    set text(font: "Noto Serif", fill: ink, lang: "en", hyphenate: false)
    set par(justify: false, leading: 0.5em)
    text(size: 44pt, weight: "bold", title)
    v(0.1cm)
    text(size: 21pt, fill: blue.darken(15%), subtitle)
    v(1fr)
    align(center, box(align(left, board)))      // canh trái trong lưới, để hàng ngắn không trôi vào giữa
    v(1.5fr)
    line(length: 2.4cm, stroke: 2pt + green)
    v(0.2cm)
    text(size: 16pt, author)
  },
)
