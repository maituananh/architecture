// Không kéo giãn chữ cho đều hai lề: tên method dài làm chữ trong dòng cách nhau rất xa.
#show par: set par(justify: false)
#show table.cell: set par(justify: false)
#show list: set par(justify: false)
#show enum: set par(justify: false)
#show quote: set par(justify: false)

// Cấp 1 là tên phần, cấp 2 là chương, cấp 3 là mục trong chương.
#show heading.where(level: 1): it => {
  pagebreak(weak: true)
  v(28%)
  align(center, text(size: 24pt, it.body))
}
#show heading.where(level: 2): it => {
  pagebreak(weak: true)
  block(below: 1.4em, text(size: 19pt, it.body))
}
#show heading.where(level: 3): it => block(above: 2em, below: 1em, sticky: true, text(size: 14pt, it.body))
#show heading.where(level: 4): it => block(above: 1.6em, below: 0.9em, sticky: true, text(size: 12pt, it.body))
// Chữ "Mục lục" không phải tên phần, không chiếm riêng một trang.
#show outline: it => {
  show heading: title => block(below: 1.2em, text(size: 19pt, title.body))
  show link: set text(fill: black)
  it
}

// Link có màu, để biết chỗ nào bấm được. Trong mục lục thì cả dòng là link nên để chữ đen.
#show link: set text(fill: rgb("#1f5a96"))

// Bảng: kẻ đủ dọc ngang, dòng tiêu đề có nền, chữ canh trái, được ngắt qua trang.
#set table(
  stroke: 0.5pt + luma(160),
  fill: (_, row) => if row == 0 { luma(232) },
)
#show table.cell: set align(left)
#show table.cell: set text(size: 10pt)
#show table.cell.where(y: 0): strong
#set table.cell(breakable: false)
#show figure.where(kind: table): set block(breakable: true)
// Tên class, tên method dài: cho xuống dòng sau dấu câu. Trong ô bảng hẹp thì cả trước chữ hoa và sau dấu
// mở ngoặc của code, để không tràn sang ô bên cạnh.
#show raw.where(block: false): code => {
  show regex("[./_,-]"): mark => mark + sym.zws
  code
}
#show table.cell: cell => {
  let cut(pair) = pair.text.first() + sym.zws + pair.text.last()
  show regex("[a-z][A-Z]"): cut
  show raw: code => {
    show regex("\\([^)]"): cut
    code
  }
  cell
}

// Khối code: có nền, để thấy ngay đâu là code đâu là lời. Khối ngắn không bị cắt đôi giữa hai trang.
// Dòng dài hơn 92 chữ thì cả khối thu nhỏ lại cho vừa, nhỏ nhất 7pt: một dấu ngoặc rơi xuống dòng dưới rất khó đọc.
#show raw.where(block: true): it => {
  let lines = it.text.split("\n")
  let longest = calc.max(..lines.map(line => line.clusters().len()))
  set text(size: calc.max(7pt, calc.min(8pt, 8pt * 92 / longest)))
  block(fill: luma(246), inset: 8pt, radius: 3pt, width: 100%, breakable: lines.len() > 30, it)
}
// Dòng nhỏ ngay trên khối code trích: tên file.
#let nguon(name) = block(above: 1.3em, below: 0.5em, sticky: true, text(size: 8.5pt, fill: luma(100), name))

// Đoạn nói thêm.
#show quote.where(block: true): it => block(
  fill: rgb("#fdf8ec"), stroke: (left: 2.5pt + rgb("#c9a24b")), inset: 10pt, width: 100%, above: 1.3em, below: 1.3em, it.body)
