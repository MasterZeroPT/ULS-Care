"""Gera 08-arquitetura.png (arquitetura funcional em 4 camadas, alinhada com main Fases 0-3 e Fases 4-6)."""
from PIL import Image, ImageDraw, ImageFont
import os

S = 2  # escala retina
W, H = 1760 * S, 1740 * S
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "png", "08-arquitetura.png")

def font(sz, bold=False):
    f = r"C:\Windows\Fonts\segoeuib.ttf" if bold else r"C:\Windows\Fonts\segoeui.ttf"
    return ImageFont.truetype(f, sz * S)

PRIMARY = "#104C4E"
DARK = "#102F31"
MUTED = "#4F6B6D"
AMBER_BG = "#FDF6E7"
AMBER_BD = "#B5893D"
AMBER_TXT = "#6E4F16"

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

def box(x, y, w, h, lines, fill="#F5F9F8", outline=PRIMARY, txt=DARK):
    rr(x, y, x + w, y + h, fill, outline, r=10, w=2)
    text_c(x + w / 2, y + h / 2, lines, font(14), fill=txt)

def band(y, h, title, fill, x0=30, x1=1730):
    rr(x0, y, x1, y + h, fill, "#6B8886", r=16, w=2)
    d.text(((x0 + 24) * S, (y + 15) * S), title, font=font(16, True), fill=PRIMARY)

def spread(n, x0=30, x1=1730, margin=30, gap=20):
    w = (x1 - x0 - 2 * margin - gap * (n - 1)) / n
    return [(x0 + margin + i * (w + gap), w) for i in range(n)]

def arrow_down(x, y0, y1, label, color=PRIMARY, label_right=True):
    d.line([x * S, y0 * S, x * S, (y1 - 10) * S], fill=color, width=3 * S // 2)
    d.polygon([(x * S, y1 * S), ((x - 10) * S, (y1 - 18) * S), ((x + 10) * S, (y1 - 18) * S)], fill=color)
    if label:
        f = font(13)
        tw = d.textlength(label, font=f)
        tx = (x + 14) * S if label_right else x * S - tw - 14 * S
        d.text((tx, ((y0 + y1) / 2 - 11) * S), label, font=f, fill=MUTED)

def arrow_bidir(x, y0, y1, label, color=PRIMARY, label_right=True):
    d.line([x * S, (y0 + 10) * S, x * S, (y1 - 10) * S], fill=color, width=3 * S // 2)
    d.polygon([(x * S, y0 * S), ((x - 9) * S, (y0 + 16) * S), ((x + 9) * S, (y0 + 16) * S)], fill=color)
    d.polygon([(x * S, y1 * S), ((x - 9) * S, (y1 - 16) * S), ((x + 9) * S, (y1 - 16) * S)], fill=color)
    if label:
        f = font(13)
        lines = label.split("\n")
        max_w = max(d.textlength(l, font=f) for l in lines)
        tx = (x + 14) * S if label_right else x * S - max_w - 14 * S
        ty = ((y0 + y1) / 2 - 11 * len(lines)) * S
        d.multiline_text((tx, ty), label, font=f, fill=MUTED, spacing=4 * S)

# Titulo e legenda de maturidade
title = "Arquitetura Funcional da ULS-Care (4 Camadas)"
d.text((W / 2 - d.textlength(title, font=font(21, True)) / 2, 16 * S), title, font=font(21, True), fill="#0D3B3D")
rr(460, 52, 860, 82, "#F5F9F8", PRIMARY, r=8, w=2)
text_c(660, 67, ["Verde: Implementado em main (Fases 0-3)"], font(13, True), fill=PRIMARY)
rr(890, 52, 1300, 82, AMBER_BG, AMBER_BD, r=8, w=2)
text_c(1095, 67, ["Âmbar: Planeado (Fases 4-6 / Produção)"], font(13, True), fill=AMBER_TXT)

BH = 84

# Camada 1
y1 = 98
band(y1, 164, "CAMADA 1 · Apresentação, Perfis e Acessibilidade  (Android · Kotlin + Jetpack Compose + MVVM)", "#EDF5F4")
for (x, w), t in zip(
    spread(3),
    [
        ["Perfis adaptativos", "Adulto e Sénior (Fases 0-3)", "Criança (F5) · Cuidador (F6)"],
        ["Acessibilidade multimodal", "Sénior 1,38× · A+ 1,22× · contraste", "TTS e voz pt-PT (Speaker / STT)"],
        ["Acesso local e proteção", "Sem conta obrigatória · PIN PBKDF2", "Biometria · allowBackup=false"],
    ],
):
    box(x, y1 + 58, w, BH, t, fill="#F5F9F8", outline=PRIMARY, txt=DARK)

# Camada 2 (pipeline local de captura/privacidade à direita; canal direto UI<->Módulos à esquerda)
y2 = y1 + 164 + 54
y3 = y2 + 164 + 54

band(y2, 164, "CAMADA 2 · Captura, Leitura e Privacidade no Telemóvel  (100% local · offline)", "#E6F0EE", x0=380, x1=1730)
for (x, w), t in zip(
    spread(4, x0=380, x1=1730, margin=24, gap=16),
    [
        ["Jetpack CameraX", "mira central + auto-zoom", "imagem só em memória"],
        ["ML Kit Barcode (bundled)", "DataMatrix (GS1) + EAN-13", "BarcodeParser local"],
        ["ML Kit OCR v2 (bundled)", "receitas, frente e chás", "OcrExtractor local"],
        ["Filtro local PII (Fase 2)", "Anonymizer (regex local)", "reforço allowlist na F4"],
    ],
):
    box(x, y2 + 58, w, BH, t, fill="#F5F9F8", outline=PRIMARY, txt=DARK)

# Seta direta esquerda (Camada 1 <-> Camada 3)
arrow_bidir(185, y1 + 164, y3, "tomas, caixas, guias,\najuda e definições", PRIMARY, label_right=True)
# Setas do pipeline de captura (Camada 1 -> Camada 2 -> Camada 3)
arrow_down(1055, y1 + 164, y2, "fotografar caixa ou receita", PRIMARY, label_right=True)
arrow_down(1055, y2 + 164, y3, "código lido ou texto anonimizado (revisão obrigatória)", PRIMARY, label_right=True)

# Camada 3
band(y3, 174, "CAMADA 3 · Módulos Funcionais e Persistência Local  (Fonte Única de Verdade · offline-first)", "#F4F8F7")
for (x, w), t, (fl, bd, tx) in zip(
    spread(6, gap=16),
    [
        ["Room (SQLite) +", "DataStore", "fonte única local"],
        ["Caixas, stock e", "deteção de", "princípio duplicado"],
        ["AlarmManager,", "notificações privadas", "e Chamada Sénior"],
        ["Consultas, dúvidas,", "resumo e catálogo", "local (Plano B)"],
        ["Guias ULSBE e", "glossário offline", "(F1-3 · Criança F5)"],
        ["Sincronização D01", "adaptador opcional", "(Cuidador · Fase 6)"],
    ],
    [
        ("#F5F9F8", PRIMARY, DARK),
        ("#F5F9F8", PRIMARY, DARK),
        ("#F5F9F8", PRIMARY, DARK),
        ("#F5F9F8", PRIMARY, DARK),
        ("#F5F9F8", PRIMARY, DARK),
        (AMBER_BG, AMBER_BD, AMBER_TXT),
    ],
):
    box(x, y3 + 60, w, 92, t, fill=fl, outline=bd, txt=tx)

# Seta centrada Camada 3 -> Camada 4
y4 = y3 + 174 + 58
arrow_down(880, y3 + 174, y4, "pedidos opcionais (só texto anonimizado · F4 / conta D01 · F6)", AMBER_BD, label_right=True)

# Camada 4 (apenas serviços remotos/opcionais)
band(y4, 326, "CAMADA 4 · Serviços Remotos, IA e Fontes Clínicas Externas  (Separação Estrita de Ambientes)", "#FFFFFF")
# Demo
dx0, dx1 = 56, 865
rr(dx0, y4 + 54, dx1, y4 + 298, "#F2F7FA", "#6B8886", r=12, w=2)
text_c((dx0 + dx1) / 2, y4 + 82, ["Ambiente de DEMONSTRAÇÃO · perfis exclusivamente fictícios"], font(15, True), fill=PRIMARY)
text_c((dx0 + dx1) / 2, y4 + 106, ["D. Maria · Ricardo · Leonor · Ana (sem dados reais de utentes)"], font(13), fill=MUTED)
for (x, w), t in zip(
    spread(2, dx0, dx1, margin=26, gap=22),
    [
        ["MedGemma 1.5 4B (llama.cpp)", "/v1/chat/completions · GBNF", "(Opcional · Fase 4)"],
        ["Firebase Auth + App Check", "Cloud Firestore UE (eur3)", "(Só Extensão D01 · Fase 6)"],
    ],
):
    box(x, y4 + 142, w, 126, t, fill=AMBER_BG, outline=AMBER_BD, txt=AMBER_TXT)

# Prod
px0, px1 = 895, 1704
rr(px0, y4 + 54, px1, y4 + 298, "#FBF8F0", AMBER_BD, r=12, w=2)
text_c((px0 + px1) / 2, y4 + 82, ["Ambiente de PRODUÇÃO · ULSBE / SPMS (Futuro)"], font(15, True), fill=AMBER_TXT)
text_c((px0 + px1) / 2, y4 + 106, ["Infraestrutura on-premise ou Cloud UE · DPA (art. 28.º) + Zero Data Retention"], font(13), fill=MUTED)
for (x, w), t in zip(
    spread(3, px0, px1, margin=18, gap=14),
    [
        ["MedGemma 27B", "(Produção UE)", "/v1/chat/completions · GBNF"],
        ["E-book ULSBE +", "INFARMED (Infomed)", "catálogo curado + backoffice"],
        ["Persistência D01", "ULS / SPMS (UE)", "auth institucional + regras"],
    ],
):
    box(x, y4 + 142, w, 126, t, fill=AMBER_BG, outline=AMBER_BD, txt=AMBER_TXT)

# Regras transversais
yr = y4 + 326 + 22
rr(30, yr, 1730, yr + 82, AMBER_BG, "#C9A36A", r=10, w=2)
text_c(
    880,
    yr + 41,
    [
        "Regras RGPD e Segurança: fotografia processada só em memória (nunca guardada nem enviada) · allowBackup=false · revisão humana obrigatória antes de alarmes",
        "área infantil estática e validada clinicamente (sem IA generativa) · 112 e SNS 24 abertos exclusivamente por ACTION_DIAL",
    ],
    font(13),
    fill="#4A3B22",
    gap=8,
)

img = img.crop((0, 0, W, int((yr + 102) * S)))
img.save(OUT)
print("OK", img.size, OUT)
