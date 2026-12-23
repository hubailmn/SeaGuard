"""Export the Markdown source to Word; use bundled Python with python-docx and Pillow."""
from pathlib import Path
import re, tempfile, math
from docx import Document
from docx.shared import Inches, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from PIL import Image, ImageDraw, ImageFont
ROOT = Path(__file__).resolve().parents[1]
FONT = '/System/Library/Fonts/Supplemental/Arial.ttf'
def diagram(kind, path):
    w,h=1500, 690
    im=Image.new('RGB',(w,h),'white'); d=ImageDraw.Draw(im)
    f=ImageFont.truetype(FONT,32); small=ImageFont.truetype(FONT,24)
    def box(x,y,ww,hh,label):
        d.rounded_rectangle((x,y,x+ww,y+hh),radius=14,fill='#E8F3F6',outline='#14647A',width=4)
        d.multiline_text((x+ww/2,y+hh/2),label,fill='#15384A',font=f,anchor='mm',align='center',spacing=5)
    def arrow(x1,y1,x2,y2,label=None):
        d.line((x1,y1,x2,y2),fill='#14647A',width=5)
        a=math.atan2(y2-y1,x2-x1); pts=[(x2,y2),(x2-20*math.cos(a-.48),y2-20*math.sin(a-.48)),(x2-20*math.cos(a+.48),y2-20*math.sin(a+.48))]
        d.polygon(pts,fill='#14647A')
        if label: d.text(((x1+x2)/2,(y1+y2)/2-16),label,fill='#15384A',font=small,anchor='mm',stroke_width=4,stroke_fill='white')
    if kind==0:
        for y,label in [(25,'Browser: owner / passenger / officer'),(170,'Presentation: Thymeleaf, Bootstrap, JS, Leaflet'),(315,'Application: MVC / REST, Security, domain services'),(460,'Data: JPA repositories / H2 or MySQL')]:
            box(190,y,1120,100,label)
        for y in (125,270,415): arrow(750,y,750,y+45)
        d.text((750,625),'Scheduled overdue monitor calls transactional application services.',font=small,fill='#15384A',anchor='mm')
    elif kind==1:
        # Relationship diagram includes each named foreign key, with role-specific links in caption.
        pos={'USERS':(15,50),'BOATS':(600,50),'TRIP_PERMITS':(600,285),'TRIP_PASSENGERS':(15,535),'ALERTS':(600,535),'NOTIFICATIONS':(1140,535)}
        for name,(x,y) in pos.items(): box(x,y,340,82,name)
        arrow(355,91,600,91,'owns 1:N');arrow(770,132,770,285,'has 1:N')
        arrow(600,326,355,576,'contains 1:N');arrow(770,367,770,535,'raises 1:N');arrow(940,326,1140,576,'describes 1:N')
        arrow(185,132,185,535,'links 0..1:N');arrow(355,132,600,285,'reviews 0..1:N')
        d.text((750,660),'Users also receive notifications and may acknowledge or resolve alerts (officers).',font=small,fill='#15384A',anchor='mm')
    else:
        for x,y,name in [(30,70,'PENDING'),(595,70,'APPROVED'),(1160,70,'ACTIVE'),(30,430,'REJECTED'),(595,430,'OVERDUE'),(1160,430,'COMPLETED')]:box(x,y,310,95,name)
        arrow(340,117,595,117,'approve');arrow(905,117,1160,117,'activate')
        arrow(185,165,185,430,'reject');arrow(1315,165,1315,430,'return')
        arrow(1160,165,905,430,'deadline');arrow(905,477,1160,477,'return')
    im.save(path)

doc=Document(); sec=doc.sections[0]
sec.page_width=Inches(8.5); sec.page_height=Inches(11)
sec.left_margin=sec.right_margin=sec.top_margin=sec.bottom_margin=Inches(1)
for style in doc.styles:
    if style.type in (1,2):
        style.font.name='Times New Roman'; style.font.size=Pt(12)
        style.font.color.rgb=RGBColor(0,0,0)
n=doc.styles['Normal']; n.paragraph_format.line_spacing=1.1; n.paragraph_format.space_after=Pt(6)
for name,size in [('Title',19),('Heading 1',15),('Heading 2',13)]:
    s=doc.styles[name];s.font.size=Pt(size);s.font.bold=True;s.paragraph_format.space_after=Pt(6);s.paragraph_format.keep_with_next=True
for b in doc.styles['Title'].element.xpath('./w:pPr/w:pBdr/w:bottom'):b.set(qn('w:val'),'nil')
footer=sec.footer.paragraphs[0];footer.alignment=WD_ALIGN_PARAGRAPH.CENTER
footer.add_run('SeaGuard | Phase 2 — ');fld=OxmlElement('w:fldSimple');fld.set(qn('w:instr'),'PAGE');footer._p.append(fld)
lines=(ROOT/'PHASE2_TECHNICAL_REPORT.md').read_text().splitlines()
i=0; diagram_n=0
with tempfile.TemporaryDirectory() as temp:
    while i<len(lines):
        line=lines[i].strip()
        if not line: i+=1; continue
        if line.startswith('# '): doc.add_heading(line[2:],0)
        elif line.startswith('## '):
            if line.startswith('## 1.'):doc.add_page_break()
            doc.add_heading(line[3:],1)
        elif line.startswith('|'):
            rows=[]
            while i<len(lines) and lines[i].strip().startswith('|'):
                cells=[c.strip() for c in lines[i].strip().strip('|').split('|')]
                if not all(re.fullmatch(r'[:\-]+',c) for c in cells): rows.append(cells)
                i+=1
            table=doc.add_table(rows=0,cols=len(rows[0]));table.style='Table Grid'
            table.autofit=False
            widths=([2.15,1.35,.85,1.1,1.05] if rows[0][0]=='Method and path' else
                    [2.55,.9875,.9875,.9875,.9875] if len(rows[0])==5 else
                    [1.45,2.35,2.7] if rows[0][0]=='Table' else
                    [2.2,4.3] if rows[0][0]=='Feature' else [6.5/len(rows[0])]*len(rows[0]))
            for col,width in zip(table.columns,widths):col.width=Inches(width)
            for k,row in enumerate(rows):
                cells=table.add_row().cells
                trpr=table.rows[-1]._tr.get_or_add_trPr();trpr.append(OxmlElement('w:cantSplit'))
                for cell,width in zip(cells,widths):cell.width=Inches(width)
                if k==0:
                    trpr=table.rows[-1]._tr.get_or_add_trPr(); trpr.append(OxmlElement('w:tblHeader'))
                for j,val in enumerate(row):
                    cells[j].text=val
                    for p in cells[j].paragraphs:
                        p.paragraph_format.space_after=Pt(3)
                        for r in p.runs:
                            r.font.size=Pt(10); r.bold=k==0
                            if rows[0][0]=='Method and path' and j==3: r.font.size=Pt(9)
                    if k==0:
                        sh=OxmlElement('w:shd');sh.set(qn('w:fill'),'E6EFF2');cells[j]._tc.get_or_add_tcPr().append(sh)
            continue
        elif line.startswith('```'):
            lang=line[3:];i+=1;body=[]
            while i<len(lines) and not lines[i].startswith('```'):body.append(lines[i]);i+=1
            if lang=='mermaid':
                path=Path(temp)/f'diagram{diagram_n}.png';diagram(diagram_n,path);diagram_n+=1
                doc.add_picture(str(path),width=Inches(6.5))
            else:
                for b in body:
                    p=doc.add_paragraph(b);p.paragraph_format.space_after=Pt(2)
                    for r in p.runs:r.font.size=Pt(10)
        else:doc.add_paragraph(line)
        i+=1
    doc.save(ROOT/'PHASE2_TECHNICAL_REPORT.docx')
