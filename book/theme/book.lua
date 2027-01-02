-- Những việc Pandoc không tự làm: ghi nguồn của code trích, ghi chữ "Kết quả" trên khối in ra sau một lệnh, chia bề
-- rộng cột theo nội dung, và giữ câu dẫn ở cùng trang với code hay bảng đứng sau nó.

local FITS = 75        -- bảng có tổng số chữ ở các cột không quá mức này thì vừa một dòng, để nguyên
local PER_LINE = 80    -- số chữ trên một dòng khi bảng rộng hết trang
local PADDING = 4      -- khoảng trống hai bên ô, tính ra số chữ
local SHORT_LIST = 20  -- danh sách file cuối chương không quá chừng này mục thì không cắt đôi giữa hai trang

-- Dòng chữ nhỏ ngay trên một khối code.
local function small_title(text, address)
  if FORMAT == 'typst' then
    local label = '"' .. text .. '"'
    if address then
      label = 'link("' .. address .. '", ' .. label .. ')'
    end
    return pandoc.RawBlock('typst', '#nguon(' .. label .. ')')
  end
  local label = address and pandoc.Link(text, address) or pandoc.Str(text)
  return pandoc.Div(pandoc.Para(label), pandoc.Attr('', { 'nguon' }))
end

local function CodeBlock(block)
  local source = block.attributes.nguon
  if not source then
    return nil
  end
  local address = block.attributes['nguon-link']
  block.attributes.nguon, block.attributes['nguon-link'] = nil, nil
  return { small_title(source, address), block }
end

-- Khối text hoặc json đứng ngay sau một lệnh là thứ lệnh đó in ra, không phải thứ người đọc phải gõ.
local function is_output(block, before)
  return before and before.t == 'CodeBlock' and before.classes:includes('bash')
    and block.t == 'CodeBlock' and (block.classes:includes('text') or block.classes:includes('json'))
end

-- Chia bề rộng theo ô dài nhất của mỗi cột. Cột nào không đủ chỗ cho từ dài nhất của nó thì được đúng chỗ đó, phần
-- còn lại chia tiếp cho các cột kia.
local function shares(longest, word)
  local share, fixed = {}, {}
  local free, length = 1, 0
  for i = 1, #longest do
    length = length + longest[i]
  end
  local again = true
  while again do
    again = false
    for i = 1, #longest do
      local least = (word[i] + PADDING) / PER_LINE
      if not fixed[i] then
        share[i] = free * longest[i] / length
        if share[i] < least and least < free and length > longest[i] then
          share[i], fixed[i], again = least, true, true
          free, length = free - least, length - longest[i]
        end
      end
    end
  end
  return share
end

-- Ô mở đầu bằng "1." thì Typst tưởng là danh sách đánh số rồi thụt dòng. Dấu cách không ngắt được chặn chuyện đó, và
-- giữ cả tên bước trên một dòng nếu tên đủ ngắn.
local function keep_step_name(cell)
  local first = cell.contents[1]
  if not first or not first.content or not first.content[1] or first.content[1].t ~= 'Str'
      or not first.content[1].text:match('^%d+%.$') then
    return
  end
  local short = utf8.len(pandoc.utils.stringify(first)) <= PER_LINE / 4
  for i, inline in ipairs(first.content) do
    if inline.t == 'Space' and (short or i == 2) then
      first.content[i] = pandoc.Str('\u{a0}')
    end
  end
end

-- EPUB và HTML: cho tên class trong bảng xuống dòng trước chữ hoa và sau dấu câu, đúng như book.typ làm cho PDF.
-- Không có chỗ này thì máy màn hình hẹp bẻ tên ở giữa một chữ. <wbr /> không đi theo khi người đọc chép tên.
local function breakable(code)
  local text = code.text:gsub('&', '&amp;'):gsub('<', '&lt;'):gsub('>', '&gt;')
  -- Pandoc viết lại cả trang khi nhúng. Trong HTML, <wbr /> thành <wbr></wbr> là sai nên phải đưa vào <wbr>.
  -- EPUB là XHTML: ở đó thẻ rỗng phải tự đóng, và <wbr></wbr> thì hợp lệ.
  local tag = FORMAT:match('^epub') and '<wbr />' or '<wbr>'
  text = text:gsub('[%./_]', '%0\1'):gsub('(%l)(%u)', '%1\1%2'):gsub('\1', tag)
  return pandoc.RawInline('html', '<code>' .. text .. '</code>')
end

local function Table(tbl)
  local longest = {}   -- ô dài nhất của mỗi cột
  local word = {}      -- từ dài nhất của mỗi cột: hẹp hơn thế thì chữ tràn sang ô bên cạnh
  for i = 1, #tbl.colspecs do
    longest[i], word[i] = 1, 1
  end
  local function measure(rows)
    for _, row in ipairs(rows) do
      for i, cell in ipairs(row.cells) do
        keep_step_name(cell)
        local text = pandoc.utils.stringify(cell.contents)
        longest[i] = math.max(longest[i], utf8.len(text))
        -- Tên class được xuống dòng trước chữ hoa và sau dấu câu, giống luật trong book.typ.
        for part in text:gsub('(%l)(%u)', '%1 %2'):gsub('[./_,-]', '%0 '):gmatch('%S+') do
          word[i] = math.max(word[i], math.min(utf8.len(part), PER_LINE / 4))
        end
      end
    end
  end
  measure(tbl.head.rows)
  for _, body in ipairs(tbl.bodies) do
    measure(body.body)
  end

  local total = 0
  for _, length in ipairs(longest) do
    total = total + length
  end
  if total > FITS then
    for i, share in ipairs(shares(longest, word)) do
      tbl.colspecs[i] = { tbl.colspecs[i][1], share }
    end
  end
  if FORMAT ~= 'typst' then      -- sau khi đo, vì đo cần chữ của ô
    tbl = tbl:walk({ Code = breakable })
  end
  return tbl
end

-- Mấy dấu viết trong bản thảo để dàn trang PDF. GitHub, EPUB và HTML không thấy gì. Chữ nhỏ dành cho bảng phải vừa một
-- trang, và phải có đủ cả dấu mở lẫn dấu đóng.
local LAYOUT = {
  ['<!-- sang trang -->'] = '#pagebreak(weak: true)',
  ['<!-- chữ nhỏ -->'] = '#[\n#set table(inset: 4pt)\n#show table.cell: set text(size: 9pt)',
  ['<!-- hết chữ nhỏ -->'] = ']',
}

local function RawBlock(block)
  local typst = LAYOUT[block.text:gsub('%s+$', '')]
  if FORMAT == 'typst' and block.format == 'html' and typst then
    return pandoc.RawBlock('typst', typst)
  end
end

-- Mục "File nhắc tới trong chương" (sách bài tập ghi "trong bài") do script thêm vào cuối chương. Để Typst tự cắt thì có trang chỉ còn một dòng.
local function is_short_file_list(title, list)
  return title and title.t == 'Header' and list and list.t == 'BulletList' and #list.content <= SHORT_LIST
    and pandoc.utils.stringify(title):match('^File nhắc tới trong ')
end

-- Chạy sau ba hàm trên, vì khối code lúc này đã có dòng ghi nguồn đứng trước.
local function Blocks(blocks)
  local result = pandoc.List()
  for i, block in ipairs(blocks) do
    local following = blocks[i + 1]
    if FORMAT == 'typst' and is_short_file_list(block, following) then
      result:extend({ pandoc.RawBlock('typst', '#block(breakable: false)['), block })
    elseif FORMAT == 'typst' and is_short_file_list(blocks[i - 1], block) then
      result:extend({ block, pandoc.RawBlock('typst', ']') })
    elseif is_output(block, blocks[i - 1]) then
      result:extend({ small_title('Kết quả'), block })
    elseif FORMAT == 'typst' and block.t == 'Para' and following and following.t ~= 'Para' and pandoc.utils.stringify(block):match(':$') then
      result:extend({ pandoc.RawBlock('typst', '#dan['), block, pandoc.RawBlock('typst', ']') })
    else
      result:insert(block)
    end
  end
  return result
end

return { { CodeBlock = CodeBlock, Table = Table, RawBlock = RawBlock }, { Blocks = Blocks } }
