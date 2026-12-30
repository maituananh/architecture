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
        for part in text:gmatch('%S+') do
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
  local sum = 0
  for i, length in ipairs(longest) do
    longest[i] = math.max(length / total, (word[i] + PADDING) / PER_LINE)
    sum = sum + longest[i]
  end
  for i, share in ipairs(longest) do
    tbl.colspecs[i] = { tbl.colspecs[i][1], share / sum }
  end
  return tbl
end
