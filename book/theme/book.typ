// Bảng: kẻ đủ dọc ngang, dòng tiêu đề có nền, chữ canh trái, được ngắt qua trang.
#set table(
  stroke: 0.5pt + luma(160),
  fill: (_, row) => if row == 0 { luma(232) },
)
#show table.cell: set align(left)
#show table.cell: set par(justify: false)
#show table.cell.where(y: 0): strong
// Tên code dài trong ô hẹp: cho xuống dòng sau dấu câu và trước chữ hoa, không để tràn sang ô bên cạnh.
#show table.cell: cell => {
  show raw: code => {
    show regex("[./(_,-]"): mark => mark + sym.zws
    show regex("[a-z][A-Z]"): pair => pair.text.first() + sym.zws + pair.text.last()
    code
  }
  cell
}
#show figure.where(kind: table): set block(breakable: true)
#show figure.where(kind: table): set align(left)

// Khối code: có nền, để thấy ngay đâu là code đâu là lời.
#show raw.where(block: true): block.with(fill: luma(246), inset: 8pt, radius: 3pt, width: 100%)
