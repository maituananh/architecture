-- Hai việc Pandoc không tự làm: ghi nguồn của code trích, và chia bề rộng cột theo nội dung.

local FITS = 75        -- bảng có tổng số chữ ở các cột không quá mức này thì vừa một dòng, để nguyên
local PER_LINE = 80    -- số chữ trên một dòng khi bảng rộng hết trang
local PADDING = 4      -- khoảng trống hai bên ô, tính ra số chữ

function CodeBlock(block)
  local source = block.attributes.nguon
  if not source then
    return nil
  end
  block.attributes.nguon = nil
  if FORMAT == 'typst' then
    return { pandoc.RawBlock('typst', '#nguon("' .. source .. '")'), block }
  end
  return { pandoc.Div(pandoc.Para(source), pandoc.Attr('', { 'nguon' })), block }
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

function Table(tbl)
  local longest = {}   -- ô dài nhất của mỗi cột
  local word = {}      -- từ dài nhất của mỗi cột: hẹp hơn thế thì chữ tràn sang ô bên cạnh
  for i = 1, #tbl.colspecs do
    longest[i], word[i] = 1, 1
  end
  local function measure(rows)
    for _, row in ipairs(rows) do
      for i, cell in ipairs(row.cells) do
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
  if total <= FITS then
    return nil
  end
  for i, share in ipairs(shares(longest, word)) do
    tbl.colspecs[i] = { tbl.colspecs[i][1], share }
  end
  return tbl
end
