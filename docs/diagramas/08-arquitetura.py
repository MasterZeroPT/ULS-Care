"""Gera 08-arquitetura.png (arquitetura funcional em 4 camadas, sem cruzamentos)."""
from PIL import Image, ImageDraw, ImageFont
import os

S = 2  # escala
W, H = 1700 * S, 1560 * S
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "png", "08-arquitetura.png")

def font(sz, bold=False):
    f = r"C:\Windows\Fonts\segoeuib.ttf" if bold else r"C:\Windows\Fonts\segoeui.ttf"
    return ImageFont.truetype(f, sz * S)

PRIMARY = "#104C4E"; DARK = "#102F31"; MUTED = "#4F6B6D"
img = Image.new("RGB", (W, H), "white")
d = ImageDraw.Draw(img)

def rr(x0, y0, x1, y1, fill, outline=PRIMARY, r=12, w=2):
    d.rounded_rectangle([x0 * S, y0 * S, x1 * S, y1 * S], radius=r * S, fill=fill, outline=outline, width=w)

def text_c(cx, cy, lines, f, fill=DARK, gap=6):
    hs = [d.textbbox((0, 0), t, font=f)[3] for t in lines]
    tot = sum(hs) + gap * S * (len(lines) - 1)
    y = cy * S - tot / 2
    for t, h in zip(lines, hs):
        w = d.textlength(t, font=f)
        d.text((cx * S - w / 2, y), t, font=f, fill=fill)
        y += h + gap * S

def box(x, y, w, h, lines, fill="#F5F9F8", outline=PRIMARY, db=False):
    rr(x, y, x + w, y + h, fill, outline, r=10, w=2)
    text_c(x + w / 2, y + h / 2, lines, font(15))

def band(y, h, title, fill, x0=30, x1=1670):
    rr(x0, y, x1, y + h, fill, "#6B8886", r=16, w=2)
    d.text(((x0 + 24) * S, (y + 16) * S), title, font=font(17, True), fill=PRIMARY)

def spread(n, x0=30, x1=1670, margin=34, gap=26):
    w = (x1 - x0 - 2 * margin - gap * (n - 1)) / n
    return [(x0 + margin + i * (w + gap), w) for i in range(n)]

def arrow(x, y0, y1, label):
    d.line([x * S, y0 * S, x * S, (y1 - 10) * S], fill=PRIMARY, width=4 * S // 2)
    d.polygon([(x * S, y1 * S), ((x - 11) * S, (y1 - 20) * S), ((x + 11) * S, (y1 - 20) * S)], fill=PRIMARY)
    d.text(((x + 18) * S, ((y0 + y1) / 2 - 12) * S), label, font=font(14), fill=MUTED)

d.text((W / 2 - d.textlength("Arquitetura Funcional da ULS-Care: 4 camadas", font=font(22, True)) / 2, 18 * S),
       "Arquitetura Funcional da ULS-Care: 4 camadas", font=font(22, True), fill="#0D3B3D")

BH = 84
# Camada 1
y = 70
band(y, 170, "CAMADA 1 · Apresentação e Acessibilidade  (Android · Kotlin + Jetpack Compose)", "#EDF5F4")
for (x, w), t in zip(spread(3), [["Perfis adaptativos", "Sénior · Adulto · Criança · Cuidador"],
                                 ["Onboarding por vídeo", "personalizado por perfil (v2)"],
                                 ["A+ (letra 1,3×) · alto contraste", "TTS pt-PT · voz para texto"]]):
    box(x, y + 62, w, BH, t)
arrow(850, y + 170, y + 170 + 62, "fotografar caixa ou receita")

# Camada 2
y = 70 + 170 + 62
band(y, 170, "CAMADA 2 · Captura, Leitura e Privacidade no Telemóvel  (100% local · funciona sem rede)", "#E6F0EE")
for (x, w), t, f in zip(spread(4), [["Jetpack CameraX", "mira central + auto-zoom"],
                                    ["ML Kit Barcode (Plano A)", "DataMatrix (lateral/verso) + EAN-13"],
                                    ["ML Kit OCR v2 Latin (Plano B)", "receitas, frente da caixa e chás"],
                                    ["Filtro local de anonimização", "nome, SNS, NIF, morada, códigos"]],
                        ["#F5F9F8"] * 3 + ["#FDF6E7"]):
    box(x, y + 62, w, BH, t, fill=f)
arrow(850, y + 170, y + 170 + 62, "código lido ou texto anonimizado")

# Camada 3
y = 70 + 2 * (170 + 62)
band(y, 170, "CAMADA 3 · Módulos Funcionais  (offline-first)", "#F4F8F7")
for (x, w), t in zip(spread(6, gap=18), [["Caixas e deteção", "de duplicação"], ["Lembretes e", "registo de tomas"],
                                         ["Consulta", "e dúvidas"], ["Literacia PNSD e", "área infantil estática"],
                                         ["Cuidador", "(permissões)"], ["Cache local", "do Firestore"]]):
    box(x, y + 62, w, BH, t)
arrow(850, y + 170, y + 170 + 62, "sincronização e pedidos (só texto anonimizado)")

# Camada 4
y = 70 + 3 * (170 + 62)
band(y, 330, "CAMADA 4 · Serviços, IA e Fontes Clínicas  (separação por ambiente)", "#FFFFFF")
# demo
dx0, dx1 = 60, 830
rr(dx0, y + 56, dx1, y + 296, "#F2F7FA", "#6B8886", r=12, w=2)
text_c((dx0 + dx1) / 2, y + 86, ["Ambiente de DEMONSTRAÇÃO · perfis 100% fictícios"], font(16, True), fill=PRIMARY)
text_c((dx0 + dx1) / 2, y + 110, ["D. Maria · Sr. António · Leonor · Ricardo · Ana"], font(14), fill=MUTED)
for (x, w), t in zip(spread(3, dx0, dx1, margin=20, gap=16), [["Firebase Auth + App Check", "(só Extensão D01 · Cuidador)"], ["Cloud Firestore (UE, eur3)", "(só Extensão D01) + regras"],
                                                             ["MedGemma 1.5 4B (llama.cpp)", "/v1/chat/completions · GBNF"]]):
    box(x, y + 150, w, BH, t)
# prod
px0, px1 = 870, 1640
rr(px0, y + 56, px1, y + 296, "#F7F5EC", "#B5893D", r=12, w=2)
text_c((px0 + px1) / 2, y + 86, ["Ambiente de PRODUÇÃO · ULSBE / SPMS"], font(16, True), fill="#7A5A1E")
text_c((px0 + px1) / 2, y + 110, ["on-premise ou Cloud UE · DPA + Zero Data Retention"], font(14), fill=MUTED)
for (x, w), t in zip(spread(3, px0, px1, margin=20, gap=16), [["MedGemma 27B (Produção)", "/v1/chat/completions · GBNF"],
                                                             ["E-book ULSBE + Infomed", "conteúdos e folhetos oficiais"],
                                                             ["Backoffice editorial", "ULSBE"]]):
    box(x, y + 150, w, BH, t, outline="#B5893D")

# Regras
yr = y + 330 + 22
rr(30, yr, 1670, yr + 78, "#FDF6E7", "#C9A36A", r=10, w=2)
text_c(850, yr + 39, ["Regras: a fotografia nunca sai do telemóvel · toda a leitura assistida tem revisão humana antes de ativar alarmes",
                      "a área infantil é 100% estática e validada clinicamente · 112 e SNS 24 abertos por ACTION_DIAL"], font(14), fill="#4A3B22", gap=8)

img = img.crop((0, 0, W, int((yr + 98) * S)))
img.save(OUT)
print("OK", img.size)

