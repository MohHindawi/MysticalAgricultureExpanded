# Generates every client asset of the Dense Growth Accelerators: the "Vents" textures for each tier, their animated
# glow strips, and the block models, blockstates and item definitions that use them.
# Run from anywhere: powershell -ExecutionPolicy Bypass -File scripts/gen-accelerator-textures.ps1
#
# Texture: MA's tier texture (MIT, BlakeBr0) with a recessed panel holding three vent slits, on every face.
#
# Glow (shown only while the block is active): a full-bright layer that lights the slits. On the sides, a band of light
# rises slit by slit. Each tier has one strip per light phase (0..2, a block's y mod 3); a strip is 48 frames and the
# band crosses 3 stacked blocks per loop, so phase 0 is the bottom third of its path and phase 2 the top. All block
# textures animate in sync, which makes the band flow from one block into the next. The top and bottom faces glow
# evenly instead.
#
# Needs MA's textures from the reference checkout in ../_reference (see README).

Add-Type -AssemblyName System.Drawing

$root = Resolve-Path (Join-Path $PSScriptRoot "..")
$maTextures = Join-Path $root "..\_reference\MysticalAgriculture\src\main\resources\assets\mysticalagriculture\textures\block"
$assets = Join-Path $root "src\main\resources\assets\mysticalagricultureexpanded"
$modId = "mysticalagricultureexpanded"

$tiers = "inferium", "prudentium", "tertium", "imperium", "supremium", "awakened_supremium"
$size = 16
$phases = 3
$period = $size * $phases   # rows the band travels before it repeats = frames per strip
$frameTime = 2              # game ticks per frame
$bandLength = 7             # bright rows at the head of the band
$activeFloor = 0.3          # how lit the slits are between bands
$endGlow = 0.6              # how lit the top/bottom slits are

$slitRows = 4, 7, 10        # top row of each 2-pixel slit
$slitColumns = 4..11
$panelMin = 2; $panelMax = 13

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
$slit = New-Color "121417"

function Save-Png($bmp, [string] $name) {
    $bmp.Save((Join-Path $assets "textures\block\$name.png"), [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
}

function Save-Json([string] $relativePath, [string] $json) {
    $path = Join-Path $assets $relativePath
    New-Item -ItemType Directory -Force (Split-Path $path) | Out-Null
    [System.IO.File]::WriteAllText($path, $json + "`n")
}

# every slit pixel as @(x, y, rowFromBottom); both rows of a slit share one row so the slit lights as a unit
$slitPixels = foreach ($y0 in $slitRows) { foreach ($x in $slitColumns) { foreach ($t in 0, 1) { , @($x, ($y0 + $t), ($size - 1 - $y0)) } } }

# --- textures -------------------------------------------------------------------------------------------------------
function New-VentTexture($base) {
    $bmp = $base.Clone([System.Drawing.Rectangle]::new(0, 0, $size, $size), $base.PixelFormat)
    foreach ($y in $panelMin..$panelMax) { foreach ($x in $panelMin..$panelMax) {
        if ($x -in $panelMin, $panelMax -or $y -in $panelMin, $panelMax) { $f = 0.5 } else { $f = 0.75 }
        $bmp.SetPixel($x, $y, (Shade $base.GetPixel($x, $y) $f))
    } }
    foreach ($px in $slitPixels) { $bmp.SetPixel($px[0], $px[1], $slit) }
    $bmp
}

function New-SideGlowStrip([System.Drawing.Color] $glow, [int] $phase) {
    $strip = New-Object System.Drawing.Bitmap $size, ($size * $period)
    foreach ($frame in 0..($period - 1)) {
        foreach ($px in $slitPixels) {
            $behind = (($frame - ($size * $phase + $px[2])) % $period + $period) % $period
            if ($behind -lt $bandLength) { $t = 1.0 - 0.09 * $behind } else { $t = $activeFloor }
            $strip.SetPixel($px[0], $frame * $size + $px[1], (Mix $slit $glow $t))
        }
    }
    $strip
}

function New-EndGlow([System.Drawing.Color] $glow) {
    $bmp = New-Object System.Drawing.Bitmap $size, $size
    foreach ($px in $slitPixels) { $bmp.SetPixel($px[0], $px[1], (Mix $slit $glow $endGlow)) }
    $bmp
}

# --- shared glow model ----------------------------------------------------------------------------------------------
$glowParent = "block/dense_growth_accelerator_glow"
Save-Json "models\$glowParent.json" @"
{
  "render_type": "minecraft:cutout_mipped",
  "ambientocclusion": false,
  "textures": {
    "particle": "#glow_end"
  },
  "elements": [
    {
      "from": [ 0, 0, 0 ],
      "to": [ 16, 16, 16 ],
      "shade": false,
      "light_emission": 15,
      "faces": {
        "north": { "uv": [ 0, 0, 16, 16 ], "texture": "#glow", "cullface": "north" },
        "south": { "uv": [ 0, 0, 16, 16 ], "texture": "#glow", "cullface": "south" },
        "west":  { "uv": [ 0, 0, 16, 16 ], "texture": "#glow", "cullface": "west" },
        "east":  { "uv": [ 0, 0, 16, 16 ], "texture": "#glow", "cullface": "east" },
        "up":    { "uv": [ 0, 0, 16, 16 ], "texture": "#glow_end", "cullface": "up" },
        "down":  { "uv": [ 0, 0, 16, 16 ], "texture": "#glow_end", "cullface": "down" }
      }
    }
  ]
}
"@

# --- per tier -------------------------------------------------------------------------------------------------------
foreach ($tier in $tiers) {
    $name = "dense_${tier}_growth_accelerator"
    $base = [System.Drawing.Bitmap]::FromFile((Join-Path $maTextures "${tier}_growth_accelerator.png"))
    $glow = Mix $white $base.GetPixel(3, 2) 0.45   # white, tinted with the tier's highlight colour

    Save-Png (New-VentTexture $base) $name
    Save-Png (New-EndGlow $glow) "${name}_glow_end"
    foreach ($phase in 0..($phases - 1)) {
        Save-Png (New-SideGlowStrip $glow $phase) "${name}_glow_$phase"
        [System.IO.File]::WriteAllText((Join-Path $assets "textures\block\${name}_glow_$phase.png.mcmeta"), "{ `"animation`": { `"frametime`": $frameTime } }`n")
        Save-Json "models\block\${name}_glow_$phase.json" @"
{
  "parent": "${modId}:$glowParent",
  "textures": {
    "glow": "${modId}:block/${name}_glow_$phase",
    "glow_end": "${modId}:block/${name}_glow_end"
  }
}
"@
    }
    $base.Dispose()

    Save-Json "models\block\$name.json" @"
{
  "parent": "minecraft:block/cube_all",
  "textures": {
    "all": "${modId}:block/$name"
  }
}
"@

    $glowParts = foreach ($phase in 0..($phases - 1)) {
        "    { `"when`": { `"active`": `"true`", `"light_phase`": `"$phase`" }, `"apply`": { `"model`": `"${modId}:block/${name}_glow_$phase`" } }"
    }
    Save-Json "blockstates\$name.json" @"
{
  "multipart": [
    { "apply": { "model": "${modId}:block/$name" } },
$($glowParts -join ",`n")
  ]
}
"@

    Save-Json "items\$name.json" @"
{
  "model": {
    "type": "minecraft:model",
    "model": "${modId}:block/$name"
  }
}
"@
}

Write-Output "Wrote Dense Growth Accelerator textures, models, blockstates and item definitions for $($tiers.Count) tiers to $assets"
