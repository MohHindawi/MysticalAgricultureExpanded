# Renders texture design proposals for the Dense Growth Accelerators as isometric preview sheets (Vents, design 6, is
# the one used in game; scripts/gen-accelerator-textures.ps1 builds the real assets).
# Run from anywhere: powershell -ExecutionPolicy Bypass -File scripts/preview-accelerator-designs.ps1
#
# Each design builds its 16x16 side and top textures from MA's real tier textures, plus a "glow path": the pixels
# that light up when the block is active, each with the row the light band reaches it at. Output goes to
# design/accelerator-textures/ (one sheet per design plus an overview). Nothing here touches the mod's assets.

Add-Type -AssemblyName System.Drawing

$root = Resolve-Path (Join-Path $PSScriptRoot "..")
$maTextures = Join-Path $root "..\_reference\MysticalAgriculture\src\main\resources\assets\mysticalagriculture\textures\block"
$outDir = Join-Path $root "design\accelerator-textures"
New-Item -ItemType Directory -Force $outDir | Out-Null

$tiers = "inferium", "prudentium", "tertium", "imperium", "supremium", "awakened_supremium"
$tierNames = "Inferium", "Prudentium", "Tertium", "Imperium", "Supremium", "Awakened"
$bandPeriod = 48     # rows the band travels before repeating (3 blocks), same as the current in-game animation
$bandLength = 7      # bright rows at the head of the band
$activeFloor = 0.3   # how lit the glow path is between bands while active

# --- colour helpers -------------------------------------------------------------------------------------------------
function New-Color([string] $hex) { [System.Drawing.ColorTranslator]::FromHtml("#$hex") }

function Mix([System.Drawing.Color] $a, [System.Drawing.Color] $b, [double] $t) {
    [System.Drawing.Color]::FromArgb(255,
        [int]($a.R + ($b.R - $a.R) * $t), [int]($a.G + ($b.G - $a.G) * $t), [int]($a.B + ($b.B - $a.B) * $t))
}

function Shade([System.Drawing.Color] $c, [double] $f) {
    [System.Drawing.Color]::FromArgb(255, [Math]::Min(255, [int]($c.R * $f)), [Math]::Min(255, [int]($c.G * $f)), [Math]::Min(255, [int]($c.B * $f)))
}

$white = New-Color "ffffff"
$black = New-Color "000000"
$steelDark = New-Color "25282c"
$steel = New-Color "4a4f56"
$steelLight = New-Color "8a919a"
$slit = New-Color "121417"

# --- texture building blocks ----------------------------------------------------------------------------------------
function Copy-Bitmap($bmp) { $bmp.Clone([System.Drawing.Rectangle]::new(0, 0, 16, 16), $bmp.PixelFormat) }
function New-Blank { New-Object System.Drawing.Bitmap 16, 16 }

function Get-Palette($base) {
    @{ Light = $base.GetPixel(3, 2); Mid = $base.GetPixel(8, 8); Dark = $base.GetPixel(13, 13); Darkest = $base.GetPixel(15, 15) }
}

# A design is a scriptblock: param($base, $p) -> @{ Side; Top; SidePath; TopPath; Glow }
#   SidePath: list of @(x, y, row) where row (0 = bottom) is when the band reaches that pixel
#   TopPath:  list of @(x, y), lit evenly while active
function New-Design([string] $name, [string] $note, [scriptblock] $build) { [pscustomobject]@{ Name = $name; Note = $note; Build = $build } }

$designs = @(
    (New-Design "1. Nine-Grid" "Each face is a 3x3 grid of tiny accelerators (9 in 1). Active: the grout lines glow and a scan line climbs through them." {
        param($base, $p)
        $grout = Mix $p.Darkest $black 0.4
        $make = {
            $bmp = New-Blank
            foreach ($y in 0..15) { foreach ($x in 0..15) {
                if ($x % 5 -eq 0 -or $y % 5 -eq 0) { $bmp.SetPixel($x, $y, $grout); continue }
                $cx = ($x - 1) % 5; $cy = ($y - 1) % 5
                $cell = $base.GetPixel([int]([Math]::Floor($x / 5)) * 5 + 2, [int]([Math]::Floor($y / 5)) * 5 + 2)
                if ($cx -eq 0 -or $cy -eq 0) { $c = Shade $cell 1.25 } elseif ($cx -eq 3 -or $cy -eq 3) { $c = Shade $cell 0.6 } else { $c = $cell }
                $bmp.SetPixel($x, $y, $c)
            } }
            $bmp
        }
        $sidePath = foreach ($y in 0..15) { foreach ($x in 1..14) { if ($x % 5 -eq 0 -or $y % 5 -eq 0) { , @($x, $y, (15 - $y)) } } }
        $topPath = foreach ($y in 1..14) { foreach ($x in 1..14) { if ($x % 5 -eq 0 -or $y % 5 -eq 0) { , @($x, $y) } } }
        @{ Side = (& $make); Top = (& $make); SidePath = $sidePath; TopPath = $topPath; Glow = (Mix $white $p.Light 0.25) }
    }),

    (New-Design "2. Conduit" "A glass tube in a steel channel runs up the middle of each side and joins the blocks above and below. Active: light pulses up the tube." {
        param($base, $p)
        $tube = Mix $p.Darkest (New-Color "1c2329") 0.5
        $side = Copy-Bitmap $base
        foreach ($y in 0..15) {
            $side.SetPixel(5, $y, $steelDark); $side.SetPixel(10, $y, $steelDark)
            $side.SetPixel(6, $y, $steel); $side.SetPixel(9, $y, $steel)
            $side.SetPixel(7, $y, $tube); $side.SetPixel(8, $y, $tube)
        }
        foreach ($y in 2, 3, 12, 13) { foreach ($x in 4, 11) { $side.SetPixel($x, $y, $steelDark) }; foreach ($x in 5, 6, 9, 10) { $side.SetPixel($x, $y, $steelLight) } }
        $top = Copy-Bitmap $base
        foreach ($y in 5..10) { foreach ($x in 5..10) { if ($x -in 5, 10 -or $y -in 5, 10) { $top.SetPixel($x, $y, $steel) } else { $top.SetPixel($x, $y, $tube) } } }
        foreach ($c in @(3, 3), @(12, 3), @(3, 12), @(12, 12)) { $top.SetPixel($c[0], $c[1], $steelLight) }
        $sidePath = foreach ($y in 0..15) { foreach ($x in 7, 8) { , @($x, $y, (15 - $y)) } }
        $topPath = foreach ($y in 6..9) { foreach ($x in 6..9) { , @($x, $y) } }
        @{ Side = $side; Top = $top; SidePath = $sidePath; TopPath = $topPath; Glow = (Mix $white $p.Light 0.3) }
    }),

    (New-Design "3. Chevrons" "Three upward chevrons carved into each side. Active: they light up one after another, bottom to top, across the whole stack." {
        param($base, $p)
        $carve = Mix $p.Darkest $black 0.3
        $side = Copy-Bitmap $base
        $sidePath = New-Object System.Collections.ArrayList
        foreach ($y0 in 1, 6, 11) {
            $pixels = foreach ($k in 0..3) { foreach ($t in 0, 1) { , @((7 - $k), ($y0 + $k + $t)); , @((8 + $k), ($y0 + $k + $t)) } }
            foreach ($px in $pixels) { $side.SetPixel($px[0], $px[1], $carve); [void]$sidePath.Add(@($px[0], $px[1], (13 - $y0))) }
            foreach ($px in $pixels) { $below = $px[1] + 1; if ($below -le 15 -and $side.GetPixel($px[0], $below).ToArgb() -ne $carve.ToArgb()) { $side.SetPixel($px[0], $below, (Shade $base.GetPixel($px[0], $below) 1.3)) } }
        }
        $top = Copy-Bitmap $base
        $topPath = foreach ($y in 0..15) { foreach ($x in 0..15) { $d = [Math]::Abs($x - 7.5) + [Math]::Abs($y - 7.5); if ($d -ge 4 -and $d -le 5) { $top.SetPixel($x, $y, $carve); , @($x, $y) } } }
        @{ Side = $side; Top = $top; SidePath = $sidePath; TopPath = $topPath; Glow = (Mix $white $p.Light 0.15) }
    }),

    (New-Design "4. Gem & Brackets" "Steel corner brackets and a cut gem in the centre, with a groove running up through it. Active: the gem shines and light runs up the groove." {
        param($base, $p)
        $groove = Mix $p.Darkest $black 0.3
        $gem = Shade $p.Light 1.15
        $decorate = {
            param($bmp, $gemMin, $gemMax)
            foreach ($i in 0..4) { foreach ($t in 0, 1) {
                foreach ($c in @($i, $t), @($t, $i), @((15 - $i), $t), @((15 - $t), $i), @($i, (15 - $t)), @($t, (15 - $i)), @((15 - $i), (15 - $t)), @((15 - $t), (15 - $i))) {
                    if ($t -eq 0) { $col = $steelDark } else { $col = $steel }
                    $bmp.SetPixel($c[0], $c[1], $col)
                }
            } }
            foreach ($c in @(1, 1), @(14, 1), @(1, 14), @(14, 14)) { $bmp.SetPixel($c[0], $c[1], $steelLight) }
            foreach ($y in ($gemMin - 1)..($gemMax + 1)) { foreach ($x in ($gemMin - 1)..($gemMax + 1)) {
                $edgeX = $x -in ($gemMin - 1), ($gemMax + 1); $edgeY = $y -in ($gemMin - 1), ($gemMax + 1)
                if ($edgeX -and $edgeY) { continue }
                if ($edgeX -or $edgeY) { $bmp.SetPixel($x, $y, $steelDark) } else { $bmp.SetPixel($x, $y, $gem) }
            } }
            $bmp.SetPixel($gemMin, $gemMin, (Mix $gem $white 0.6))
            $bmp.SetPixel($gemMax, $gemMax, (Shade $gem 0.7))
        }
        $side = Copy-Bitmap $base
        foreach ($y in 0..15) { foreach ($x in 7, 8) { $side.SetPixel($x, $y, $groove) } }
        & $decorate $side 6 9
        $top = Copy-Bitmap $base
        & $decorate $top 6 9
        $sidePath = foreach ($y in 0..15) { foreach ($x in 0..15) { $inGem = $x -ge 6 -and $x -le 9 -and $y -ge 6 -and $y -le 9; if (($x -in 7, 8 -and ($y -le 4 -or $y -ge 11)) -or $inGem) { , @($x, $y, (15 - $y)) } } }
        $topPath = foreach ($y in 6..9) { foreach ($x in 6..9) { , @($x, $y) } }
        @{ Side = $side; Top = $top; SidePath = $sidePath; TopPath = $topPath; Glow = (Mix $white $p.Light 0.35) }
    }),

    (New-Design "5. Circuit" "The block becomes a dark circuit board in its tier colour, with traces that leave the top and bottom edges and connect through the stack. Active: current flows up the traces." {
        param($base, $p)
        $board = { param($bmp) foreach ($y in 0..15) { foreach ($x in 0..15) { $bmp.SetPixel($x, $y, (Shade $base.GetPixel($x, $y) 0.45)) } } }
        $trace = Shade $p.Light 1.05
        $pad = Mix $p.Light $white 0.35
        $side = New-Blank; & $board $side
        $traceSet = @{}
        foreach ($y in 0..15) { $traceSet["3,$y"] = $true; $traceSet["12,$y"] = $true }
        foreach ($x in 3..7) { $traceSet["$x,4"] = $true }
        foreach ($y in 4..11) { $traceSet["7,$y"] = $true }
        foreach ($x in 7..12) { $traceSet["$x,11"] = $true }
        foreach ($x in 10..12) { $traceSet["$x,7"] = $true }
        $pads = @("6,3", "7,3", "6,4", "7,4", "9,6", "10,6", "9,7", "10,7", "7,11", "8,11", "7,12", "8,12")
        $sidePath = New-Object System.Collections.ArrayList
        foreach ($key in @($traceSet.Keys) + $pads) {
            $x, $y = $key.Split(',') | ForEach-Object { [int] $_ }
            if ($pads -contains $key) { $side.SetPixel($x, $y, $pad) } else { $side.SetPixel($x, $y, $trace) }
            [void]$sidePath.Add(@($x, $y, (15 - $y)))
        }
        $top = New-Blank; & $board $top
        $topPath = New-Object System.Collections.ArrayList
        foreach ($i in 0..15) { foreach ($c in @(3, $i), @(12, $i), @($i, 3), @($i, 12)) { $top.SetPixel($c[0], $c[1], $trace); [void]$topPath.Add($c) } }
        foreach ($y in 6..9) { foreach ($x in 6..9) { if ($x -in 6, 9 -or $y -in 6, 9) { $top.SetPixel($x, $y, $steel) } else { $top.SetPixel($x, $y, $pad); [void]$topPath.Add(@($x, $y)) } } }
        @{ Side = $side; Top = $top; SidePath = $sidePath; TopPath = $topPath; Glow = (Mix $white $p.Light 0.3) }
    }),

    (New-Design "6. Vents" "A recessed panel with three vent slits on each side, like a pressurised machine. Active: the slits glow from inside, rising slit by slit up the stack." {
        param($base, $p)
        $make = {
            $bmp = Copy-Bitmap $base
            foreach ($y in 2..13) { foreach ($x in 2..13) {
                if ($x -in 2, 13 -or $y -in 2, 13) { $bmp.SetPixel($x, $y, (Shade $base.GetPixel($x, $y) 0.5)) } else { $bmp.SetPixel($x, $y, (Shade $base.GetPixel($x, $y) 0.75)) }
            } }
            foreach ($y0 in 4, 7, 10) { foreach ($x in 4..11) {
                $bmp.SetPixel($x, $y0, $slit); $bmp.SetPixel($x, $y0 + 1, $slit)
                $bmp.SetPixel($x, $y0 + 2, (Shade $base.GetPixel($x, $y0 + 2) 0.95))
            } }
            $bmp
        }
        $sidePath = foreach ($y0 in 4, 7, 10) { foreach ($x in 4..11) { foreach ($t in 0, 1) { , @($x, ($y0 + $t), (15 - $y0)) } } }
        $topPath = foreach ($y0 in 4, 7, 10) { foreach ($x in 4..11) { foreach ($t in 0, 1) { , @($x, ($y0 + $t)) } } }
        @{ Side = (& $make); Top = (& $make); SidePath = $sidePath; TopPath = $topPath; Glow = (Mix $white $p.Light 0.45) }
    })
)

# --- glow layers ----------------------------------------------------------------------------------------------------
# Full-bright overlay for an active block. $phase is the block's place in the 3-block band path (0 = bottom) and
# $head the row (0..47) the band's head is at. Pixels between bands sit at $activeFloor.
function New-SideGlow($tex, [int] $phase, [int] $head) {
    $bmp = New-Blank
    foreach ($px in $tex.SidePath) {
        $rowFromBottom = 16 * $phase + $px[2]
        $behind = (($head - $rowFromBottom) % $bandPeriod + $bandPeriod) % $bandPeriod
        if ($behind -lt $bandLength) { $t = 1.0 - 0.09 * $behind } else { $t = $activeFloor }
        $bmp.SetPixel($px[0], $px[1], (Mix $tex.Side.GetPixel($px[0], $px[1]) $tex.Glow $t))
    }
    $bmp
}

function New-TopGlow($tex) {
    $bmp = New-Blank
    foreach ($px in $tex.TopPath) { $bmp.SetPixel($px[0], $px[1], (Mix $tex.Top.GetPixel($px[0], $px[1]) $tex.Glow 0.75)) }
    $bmp
}

# --- isometric rendering --------------------------------------------------------------------------------------------
function Draw-Face($g, $bmp, [double[]] $a, [double[]] $b, [double[]] $c, [double] $shade) {
    $pts = [System.Drawing.PointF[]]@(
        (New-Object System.Drawing.PointF $a[0], $a[1]),
        (New-Object System.Drawing.PointF $b[0], $b[1]),
        (New-Object System.Drawing.PointF $c[0], $c[1]))
    $ia = New-Object System.Drawing.Imaging.ImageAttributes
    $m = New-Object System.Drawing.Imaging.ColorMatrix
    $m.Matrix00 = $shade; $m.Matrix11 = $shade; $m.Matrix22 = $shade
    $ia.SetColorMatrix($m)
    $ia.SetWrapMode([System.Drawing.Drawing2D.WrapMode]::TileFlipXY)
    $g.DrawImage($bmp, $pts, (New-Object System.Drawing.RectangleF 0, 0, 16, 16), [System.Drawing.GraphicsUnit]::Pixel, $ia)
    $ia.Dispose()
}

# Draws one cube whose top (back) corner is at ($x, $y). $L = edge length on screen.
function Draw-Cube($g, [double] $x, [double] $y, [double] $L, $side, $top, $sideGlow, $topGlow) {
    $ux = 0.875 * $L; $uy = 0.5 * $L
    $T = @($x, $y); $U = @(($x + $ux), ($y + $uy)); $V = @(($x - $ux), ($y + $uy)); $F = @($x, ($y + 2 * $uy))
    $Vd = @($V[0], ($V[1] + $L)); $Fd = @($F[0], ($F[1] + $L))
    Draw-Face $g $top $T $U $V 1.0
    Draw-Face $g $side $V $F $Vd 0.8
    Draw-Face $g $side $F $U $Fd 0.62
    if ($topGlow) { Draw-Face $g $topGlow $T $U $V 1.0 }
    if ($sideGlow) { Draw-Face $g $sideGlow $V $F $Vd 1.0; Draw-Face $g $sideGlow $F $U $Fd 1.0 }
}

# Draws a column of blocks, bottom first; $stack is a list of texture sets, bottom to top.
function Draw-Stack($g, [double] $x, [double] $yBottom, [double] $L, $stack, [bool] $active, [int] $head) {
    for ($i = 0; $i -lt $stack.Count; $i++) {
        $tex = $stack[$i]
        $sg = $null; $tg = $null
        if ($active) { $sg = New-SideGlow $tex ($i % 3) $head; $tg = New-TopGlow $tex }
        Draw-Cube $g $x ($yBottom - $i * $L) $L $tex.Side $tex.Top $sg $tg
    }
}

# --- build every design for every tier ------------------------------------------------------------------------------
$bases = foreach ($t in $tiers) { [System.Drawing.Bitmap]::FromFile((Join-Path $maTextures "${t}_growth_accelerator.png")) }
$built = @{}
foreach ($d in $designs) {
    $built[$d.Name] = foreach ($b in $bases) { [pscustomobject](& $d.Build $b (Get-Palette $b)) }
}

$bg = New-Color "2b2d31"
$titleFont = New-Object System.Drawing.Font "Segoe UI", 18, ([System.Drawing.FontStyle]::Bold)
$labelFont = New-Object System.Drawing.Font "Segoe UI", 11
$smallFont = New-Object System.Drawing.Font "Segoe UI", 9
$textBrush = New-Object System.Drawing.SolidBrush (New-Color "e8e8e8")
$dimBrush = New-Object System.Drawing.SolidBrush (New-Color "a0a4aa")

function New-Sheet([int] $w, [int] $h) {
    $bmp = New-Object System.Drawing.Bitmap $w, $h
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.Clear($bg)
    $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::NearestNeighbor
    $g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::Half
    $g.TextRenderingHint = [System.Drawing.Text.TextRenderingHint]::AntiAliasGridFit
    @($bmp, $g)
}

# mixed stack shown on each sheet, bottom to top: Awakened, Imperium, Tertium, Prudentium, Inferium
$stackTiers = 5, 3, 2, 1, 0

# --- one sheet per design -------------------------------------------------------------------------------------------
$L = 56; $cubeW = [int](1.75 * $L); $gap = 26
$sheetW = 60 + 6 * ($cubeW + $gap) + 2 * ($cubeW + 40) + 40
$sheetH = 700
$index = 1
foreach ($d in $designs) {
    $sets = $built[$d.Name]
    $bmp, $g = New-Sheet $sheetW $sheetH
    $g.DrawString($d.Name, $titleFont, $textBrush, 24, 16)
    $g.DrawString($d.Note, $labelFont, $dimBrush, (New-Object System.Drawing.RectangleF 26, 52, ($sheetW - 50), 40))

    foreach ($row in 0, 1) {
        $active = $row -eq 1
        $yTop = 130 + $row * 250
        if ($active) { $rowLabel = "Active (one frame of the animation)" } else { $rowLabel = "Idle" }
        $g.DrawString($rowLabel, $labelFont, $textBrush, 26, $yTop - 34)
        for ($i = 0; $i -lt 6; $i++) {
            $cx = 60 + $i * ($cubeW + $gap) + $cubeW / 2
            $tex = $sets[$i]
            $sg = $null; $tg = $null
            if ($active) { $sg = New-SideGlow $tex 0 9; $tg = New-TopGlow $tex }
            Draw-Cube $g $cx $yTop $L $tex.Side $tex.Top $sg $tg
            $size = $g.MeasureString($tierNames[$i], $smallFont)
            $g.DrawString($tierNames[$i], $smallFont, $dimBrush, ($cx - $size.Width / 2), ($yTop + 2 * $L + 8))
        }
    }

    $stack = foreach ($t in $stackTiers) { $sets[$t] }
    $baseX = 60 + 6 * ($cubeW + $gap) + 20
    foreach ($k in 0, 1) {
        $sx = $baseX + $k * ($cubeW + 40) + $cubeW / 2
        $yBottom = $sheetH - 70 - 2 * $L
        Draw-Stack $g $sx $yBottom $L $stack ($k -eq 1) 26
        if ($k -eq 1) { $caption = "Stack, active" } else { $caption = "Stack, idle" }
        $size = $g.MeasureString($caption, $smallFont)
        $g.DrawString($caption, $smallFont, $dimBrush, ($sx - $size.Width / 2), ($sheetH - 50))
    }

    $file = "{0:d2}-{1}.png" -f $index, (($d.Name -replace '^\d+\.\s*', '') -replace '[^A-Za-z]+', '-').ToLower().Trim('-')
    $bmp.Save((Join-Path $outDir $file), [System.Drawing.Imaging.ImageFormat]::Png)
    $g.Dispose(); $bmp.Dispose()
    $index++
}

# --- overview: every design in one image ----------------------------------------------------------------------------
$L = 34; $cubeW = [int](1.75 * $L); $gap = 10
$labelW = 190
$rowH = 6 * $L + 40
$overW = $labelW + 6 * ($cubeW + $gap) + 30 + 6 * ($cubeW + $gap) + 30 + 2 * ($cubeW + 24) + 20
$overH = 90 + $designs.Count * $rowH
$bmp, $g = New-Sheet $overW $overH
$g.DrawString("Dense Growth Accelerator texture proposals", $titleFont, $textBrush, 20, 14)
$g.DrawString("Each row: 6 tiers idle | 6 tiers active | mixed 5-block stack idle and active (Awakened at the bottom, Inferium on top)", $labelFont, $dimBrush, 22, 50)
for ($r = 0; $r -lt $designs.Count; $r++) {
    $d = $designs[$r]; $sets = $built[$d.Name]
    $rowTop = 90 + $r * $rowH
    $g.DrawString($d.Name, $labelFont, $textBrush, 20, ($rowTop + $rowH / 2 - 12))
    $yCube = $rowTop + $rowH - 2 * $L - 20
    foreach ($half in 0, 1) {
        for ($i = 0; $i -lt 6; $i++) {
            $cx = $labelW + $half * (6 * ($cubeW + $gap) + 30) + $i * ($cubeW + $gap) + $cubeW / 2
            $tex = $sets[$i]; $sg = $null; $tg = $null
            if ($half -eq 1) { $sg = New-SideGlow $tex 0 9; $tg = New-TopGlow $tex }
            Draw-Cube $g $cx $yCube $L $tex.Side $tex.Top $sg $tg
        }
    }
    $stack = foreach ($t in $stackTiers) { $sets[$t] }
    foreach ($k in 0, 1) {
        $sx = $labelW + 2 * (6 * ($cubeW + $gap) + 30) + $k * ($cubeW + 24) + $cubeW / 2
        Draw-Stack $g $sx $yCube ([double]($L * 0.62)) $stack ($k -eq 1) 26
    }
}
$bmp.Save((Join-Path $outDir "overview.png"), [System.Drawing.Imaging.ImageFormat]::Png)
$g.Dispose(); $bmp.Dispose()

Write-Output "Wrote $($designs.Count) design sheets and overview.png to $outDir"
