// Khuôn của bản PDF. Pandoc điền nội dung vào các chỗ nằm giữa hai dấu đô la, Typst dựng thành trang.
// Tên sách, tên tác giả đi qua --input, để bìa và thông tin của file dùng chung một nguồn.
#import "$cover-file$": cover

#let title = sys.inputs.title + if sys.inputs.subtitle != "" { ": " + sys.inputs.subtitle }
#set document(title: title, author: if sys.inputs.author == "" { () } else { sys.inputs.author })
#set text(font: "Noto Serif", size: 11pt, lang: "$lang$")
#show raw: set text(font: "Noto Sans Mono")
#set smartquote(enabled: false)
// Không kéo giãn chữ cho đều hai lề: tên method dài làm chữ trong dòng cách nhau rất xa.
#set par(justify: false, leading: 0.68em)

// Đầu trang ghi tên chương đang đọc, trừ trang tên phần và trang mở đầu chương.
#let running-title = context {
  let openings = query(selector(heading.where(level: 1)).or(heading.where(level: 2)))
  let page = here().page()
  if openings.any(it => it.location().page() == page) { return }
  let earlier = openings.filter(it => it.location().page() < page)
  if earlier.len() == 0 or earlier.last().level == 1 { return }
  set text(size: 8.5pt, fill: luma(110))
  stack(spacing: 5pt, earlier.last().body, line(length: 100%, stroke: 0.4pt + luma(200)))
}
#set page(paper: "a4", margin: (x: 2.2cm, top: 2.5cm, bottom: 2.3cm), numbering: "1", header: running-title)

#set terms(hanging-indent: 1.5em)
#set figure.caption(position: bottom)
#let divider() = line(length: 100%, stroke: 0.5pt + luma(180))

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

// Bảng: kẻ đủ dọc ngang, dòng tiêu đề có nền, chữ canh trái.
#set table(
  inset: 6pt,
  stroke: 0.5pt + luma(160),
  fill: (_, row) => if row == 0 { luma(232) },
)
#show table.cell: set align(left)
#show table.cell: set text(size: 10pt)
#show table.cell.where(y: 0): strong
#set table.cell(breakable: false)
// Bảng từ bảy dòng trở lên thì được ngắt qua trang. Bảng ngắn thì không: cắt đôi là người đọc phải lật qua lật lại.
#let table-rows(it) = {
  if it.func() == table {
    let columns = if type(it.columns) == int { it.columns } else { it.columns.len() }
    it.children.filter(child => child.func() == table.cell).len() / columns
  } else if it.has("body") {
    table-rows(it.body)
  } else if it.has("children") {
    it.children.map(table-rows).sum(default: 0)
  } else { 0 }
}
#show figure.where(kind: table): set block(breakable: true)
#show figure.where(kind: table): it => block(width: 100%, breakable: table-rows(it) >= 7, it)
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
// Câu dẫn vào code, bảng, hình: không để nó nằm lại một mình ở cuối trang trước.
#let dan(sentence) = block(sticky: true, sentence)

// Đoạn nói thêm.
#show quote.where(block: true): it => block(
  fill: rgb("#fdf8ec"), stroke: (left: 2.5pt + rgb("#c9a24b")), inset: 10pt, width: 100%, above: 1.3em, below: 1.3em, it.body)

$if(highlighting-definitions)$
$highlighting-definitions$
$endif$
#cover(sys.inputs.cover-title, sys.inputs.cover-subtitle, sys.inputs.author)

#outline(title: "$toc-title$", depth: $toc-depth$)

$body$
