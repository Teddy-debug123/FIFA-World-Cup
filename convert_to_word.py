import sys
import re

def read_markdown(filepath):
    with open(filepath, 'r', encoding='utf-8') as f:
        return f.read()

def parse_markdown(markdown):
    lines = markdown.split('\n')
    content = []
    in_code_block = False
    in_table = False
    
    for line in lines:
        if line.startswith('```'):
            in_code_block = not in_code_block
            continue
        
        if in_code_block:
            content.append(f'<w:p><w:r><w:rPr><w:rFonts w:ascii="Courier New" w:hAnsi="Courier New"/><w:sz w:val="20"/><w:color w:val="0070C0"/></w:rPr><w:t>{escape_xml(line)}</w:t></w:r></w:p>')
            continue
        
        if line.startswith('# '):
            content.append(f'<w:p><w:pPr><w:spacing w:before="300" w:after="100"/></w:pPr><w:r><w:rPr><w:b/><w:sz w:val="40"/></w:rPr><w:t>{escape_xml(line[2:])}</w:t></w:r></w:p>')
        elif line.startswith('## '):
            content.append(f'<w:p><w:pPr><w:spacing w:before="200" w:after="100"/></w:pPr><w:r><w:rPr><w:b/><w:sz w:val="32"/></w:rPr><w:t>{escape_xml(line[3:])}</w:t></w:r></w:p>')
        elif line.startswith('### '):
            content.append(f'<w:p><w:pPr><w:spacing w:before="150" w:after="50"/></w:pPr><w:r><w:rPr><w:b/><w:sz w:val="28"/></w:rPr><w:t>{escape_xml(line[4:])}</w:t></w:r></w:p>')
        elif line.startswith('- ') or line.startswith('* '):
            content.append(f'<w:p><w:pPr><w:ind w:left="200"/></w:pPr><w:r><w:t>• {escape_xml(line[2:])}</w:t></w:r></w:p>')
        elif '|' in line and '---' in line:
            in_table = True
            continue
        elif '|' in line and in_table:
            cells = line.split('|')[1:-1]
            cells = [escape_xml(c.strip()) for c in cells]
            row_content = ''.join([f'<w:tc><w:tcPr><w:tcW w:w="2000" w:type="dxa"/></w:tcPr><w:p><w:r><w:t>{c}</w:t></w:r></w:p></w:tc>' for c in cells])
            content.append(f'<w:tr>{row_content}</w:tr>')
        elif not line.strip():
            content.append('<w:p></w:p>')
        else:
            line = re.sub(r'\*\*(.+?)\*\*', r'\1', line)
            line = re.sub(r'\[([^\]]+)\]\([^)]+\)', r'\1', line)
            line = re.sub(r'`(.+?)`', r'\1', line)
            content.append(f'<w:p><w:pPr><w:ind w:firstLine="400"/><w:spacing w:before="20" w:after="20"/></w:pPr><w:r><w:rPr><w:sz w:val="22"/></w:rPr><w:t>{escape_xml(line)}</w:t></w:r></w:p>')
    
    return '\n'.join(content)

def escape_xml(text):
    text = text.replace('&', '&amp;')
    text = text.replace('<', '&lt;')
    text = text.replace('>', '&gt;')
    text = text.replace('"', '&quot;')
    return text

def generate_docx(content):
    docx_content = f'''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
<w:body>
{content}
</w:body>
</w:document>'''
    return docx_content

def main():
    if len(sys.argv) < 3:
        print('用法: python convert_to_word.py <input.md> <output.docx>')
        sys.exit(1)
    
    input_file = sys.argv[1]
    output_file = sys.argv[2]
    
    markdown = read_markdown(input_file)
    content = parse_markdown(markdown)
    
    import zipfile
    import os
    
    with zipfile.ZipFile(output_file, 'w') as zf:
        zf.writestr('word/document.xml', generate_docx(content))
        zf.writestr('_rels/.rels', '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
</Relationships>''')
        zf.writestr('word/_rels/document.xml.rels', '<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"/>')
        zf.writestr('[Content_Types].xml', '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
<Default Extension="xml" ContentType="application/xml"/>
<Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
</Types>''')
        zf.writestr('word/styles.xml', '''<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:styles xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
<w:style w:type="paragraph" w:styleId="Normal"><w:name w:val="Normal"/></w:style>
</w:styles>''')
    
    print(f'Word文档生成成功: {output_file}')

if __name__ == '__main__':
    main()
