package com.yuurisan.kincatcher;

final class ThemePalette {
    boolean dark;

    int bg;
    int bgSoft;

    int surface1;
    int surface2;
    int surface3;
    int surface4;
    int surfacePop;

    int fill;
    int fillHover;
    int sep;
    int hairline;
    int hairline2;

    int label;
    int label2;
    int label3;

    int accent;
    int accentFg;
    int accentSoft;
    int accentLine;
    int accentA;

    int primary1;
    int primary2;
    int primaryFg;
    int primaryEdge;

    int brand1;
    int brand2;
    int brand3;
    int brandFg;
    int brandEdge;

    int green;
    int greenSoft;
    int greenLine;

    int orange;
    int orangeSoft;
    int orangeLine;

    int red;
    int redSoft;
    int redLine;
    int dangerFg;

    int scrim;
    int backdrop1;
    int backdrop2;
    int blob1;
    int blob2;
    int blob3;

    int browserSurface;
    int browserBar;
    int codeBg;
    int codeFg;

    private ThemePalette() {
    }

    static ThemePalette light() {
        ThemePalette p = new ThemePalette();
        p.dark = false;
        p.bg = 0xFFEEF1F7;
        p.bgSoft = 0xFFF6F8FC;

        p.surface1 = 0xB8FFFFFF;
        p.surface2 = 0xDBFFFFFF;
        p.surface3 = 0xF5FFFFFF;
        p.surface4 = 0xFFFFFFFF;
        p.surfacePop = 0xF7FFFFFF;

        p.fill = 0x12383E5A;
        p.fillHover = 0x1F383E5A;
        p.sep = 0x141E2846;
        p.hairline = 0x1F1E2846;
        p.hairline2 = 0x331E2846;

        p.label = 0xFF14161D;
        p.label2 = 0xCC1C202E;
        p.label3 = 0x9E1C202E;

        p.accent = 0xFF0A7CFF;
        p.accentFg = 0xFF0060CC;
        p.accentSoft = 0x1A0A7CFF;
        p.accentLine = 0x570A7CFF;
        p.accentA = 0x1F0A7CFF;

        p.primary1 = 0xFF3B9DFF;
        p.primary2 = 0xFF0A84FF;
        p.primaryFg = 0xFFFFFFFF;
        p.primaryEdge = 0x24FFFFFF;

        p.brand1 = 0xFF4DA3FF;
        p.brand2 = 0xFF0A84FF;
        p.brand3 = 0xFF6A5CFF;
        p.brandFg = 0xFFFFFFFF;
        p.brandEdge = 0x33FFFFFF;

        p.green = 0xFF1A9E45;
        p.greenSoft = 0x1F1A9E45;
        p.greenLine = 0x471A9E45;

        p.orange = 0xFFC97300;
        p.orangeSoft = 0x1FC97300;
        p.orangeLine = 0x47C97300;

        p.red = 0xFFD92D24;
        p.redSoft = 0x1AD92D24;
        p.redLine = 0x47D92D24;
        p.dangerFg = 0xFFBF171F;

        p.scrim = 0x4D101422;
        p.backdrop1 = 0xF2FFFFFF;
        p.backdrop2 = 0x739EBEF0;
        p.blob1 = 0xFF8FBAFF;
        p.blob2 = 0xFFB9A8FF;
        p.blob3 = 0xFF9BD8FF;

        p.browserSurface = 0xFFFFFFFF;
        p.browserBar = 0xFFF6F8FC;
        p.codeBg = 0x0D1E2846;
        p.codeFg = 0xFF242833;
        return p;
    }

    static ThemePalette dark() {
        ThemePalette p = new ThemePalette();
        p.dark = true;
        p.bg = 0xFF07070B;
        p.bgSoft = 0xFF0C0C12;

        p.surface1 = 0x0DFFFFFF;
        p.surface2 = 0x14FFFFFF;
        p.surface3 = 0x1DFFFFFF;
        p.surface4 = 0x2BFFFFFF;
        p.surfacePop = 0xF01E1F26;

        p.fill = 0x297C8098;
        p.fillHover = 0x3D7C8098;
        p.sep = 0x14FFFFFF;
        p.hairline = 0x1CFFFFFF;
        p.hairline2 = 0x30FFFFFF;

        p.label = 0xFFF7F8FC;
        p.label2 = 0xD1E4E9F6;
        p.label3 = 0x9EE4E9F6;

        p.accent = 0xFFF2F2F6;
        p.accentFg = 0xFFEDEDF2;
        p.accentSoft = 0x14FFFFFF;
        p.accentLine = 0x33FFFFFF;
        p.accentA = 0x24FFFFFF;

        p.primary1 = 0xFFFFFFFF;
        p.primary2 = 0xFFDCDCE3;
        p.primaryFg = 0xFF0B0B0F;
        p.primaryEdge = 0x2EFFFFFF;

        p.brand1 = 0xFF34343B;
        p.brand2 = 0xFF17171C;
        p.brand3 = 0xFF26262D;
        p.brandFg = 0xFFF4F4F8;
        p.brandEdge = 0x24FFFFFF;

        p.green = 0xFF3DDC6A;
        p.greenSoft = 0x243DDC6A;
        p.greenLine = 0x4D3DDC6A;

        p.orange = 0xFFFFAB2E;
        p.orangeSoft = 0x24FFAB2E;
        p.orangeLine = 0x4DFFAB2E;

        p.red = 0xFFFF5A4F;
        p.redSoft = 0x24FF5A4F;
        p.redLine = 0x52FF5A4F;
        p.dangerFg = 0xFFFF9A93;

        p.scrim = 0x8F030408;
        p.backdrop1 = 0x0EFFFFFF;
        p.backdrop2 = 0x08FFFFFF;
        p.blob1 = 0xFF2E63D8;
        p.blob2 = 0xFF6B4BE0;
        p.blob3 = 0xFF1F7AA8;

        p.browserSurface = 0xFF0C0C12;
        p.browserBar = 0xFF0C0C12;
        p.codeBg = 0x47000000;
        p.codeFg = 0xEDE9EDF9;
        return p;
    }
}
