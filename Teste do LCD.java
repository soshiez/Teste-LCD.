#include <LovyanGFX.hpp>

class LGFX : public lgfx::LGFX_Device {
public:
  lgfx::Panel_GC9A01 _panel_instance;
  lgfx::Bus_SPI _bus_instance;
  lgfx::Light_PWM _light_instance;

  LGFX(void) {
    {
      auto cfg = _bus_instance.config();
      cfg.spi_host = SPI2_HOST;  // HSPI no ESP32-S3
      cfg.spi_mode = 0;
      cfg.freq_write = 40000000;  // 40MHz para GC9A01
      cfg.freq_read = 20000000;
      cfg.spi_3wire = true;
      cfg.use_lock = true;
      cfg.dma_channel = SPI_DMA_CH_AUTO;
      
      // os meus pinos
      cfg.pin_sclk = 41;
      cfg.pin_mosi = 48;
      cfg.pin_miso = -1;  // Não usado
      cfg.pin_dc   = 2;

      _bus_instance.config(cfg);
      _panel_instance.setBus(&_bus_instance);
    }

    {
      auto cfg = _panel_instance.config();
      cfg.pin_cs   = 42;
      cfg.pin_rst  = 4;
      cfg.pin_busy = -1;
      cfg.memory_width = 240;
      cfg.memory_height = 240;
      cfg.panel_width = 240;
      cfg.panel_height = 240;
      cfg.offset_x = 0;
      cfg.offset_y = 0;
      cfg.offset_rotation = 0;
      cfg.dummy_read_pixel = 8;
      cfg.dummy_read_bits = 1;
      cfg.readable = true;
      cfg.invert = true;       
      cfg.rgb_order = false;    
      cfg.dlen_16bit = false;
      cfg.bus_shared = true;

      _panel_instance.config(cfg);
    }

    {
      auto cfg = _light_instance.config();
      cfg.pin_bl = 46;
      cfg.invert = false;      
      cfg.freq = 44100;
      cfg.pwm_channel = 7;

      _light_instance.config(cfg);
      _panel_instance.setLight(&_light_instance);
    }

    setPanel(&_panel_instance);
  }
};

LGFX tft;

void setup() {
  Serial.begin(115200);
  delay(1000);
  
  Serial.println("Inicializando GC9A01 com LovyanGFX...");
  
  tft.init();
  tft.setRotation(0);
  tft.setBrightness(128);
  
  tft.fillScreen(TFT_BLACK);
  tft.setTextColor(TFT_WHITE);
  tft.setCursor(20, 20);
  tft.setFont(&fonts::Font4);
  tft.println("GC9A01 Funcionando!");
  tft.println("Waveshare 1.28\"");
  tft.println("ESP32-S3 Freenove");
  
  delay(2000);
  
  // pra desenhar relogio simples
  drawClockFace();
}

void drawClockFace() {
  tft.fillScreen(TFT_BLACK);
  
  // relogioooooo
  tft.drawCircle(120, 120, 100, TFT_WHITE);
  tft.fillCircle(120, 120, 5, TFT_RED);
  
  // marcar as horas
  for(int i = 0; i < 12; i++) {
    float angle = i * PI / 6;
    int x1 = 120 + 85 * sin(angle);
    int y1 = 120 - 85 * cos(angle);
    int x2 = 120 + 95 * sin(angle);
    int y2 = 120 - 95 * cos(angle);
    tft.drawLine(x1, y1, x2, y2, TFT_WHITE);
  }
}

void loop() {
  static float seconds = 0;
  static unsigned long lastUpdate = 0;
  
  if(millis() - lastUpdate > 1000) {
    seconds += PI / 30;  // 6 graus por segundo
    
    // aapaga ponteiros anteriores
    tft.fillCircle(120, 120, 90, TFT_BLACK);
    tft.drawCircle(120, 120, 100, TFT_WHITE);
    tft.fillCircle(120, 120, 5, TFT_RED);
    
    // Ddesenha ponteiro dos segundos
    int x_sec = 120 + 70 * sin(seconds);
    int y_sec = 120 - 70 * cos(seconds);
    tft.drawLine(120, 120, x_sec, y_sec, TFT_RED);
    
    // Pontpnteiro dos minutos 
    int x_min = 120 + 60 * sin(seconds / 60);
    int y_min = 120 - 60 * cos(seconds / 60);
    tft.drawLine(120, 120, x_min, y_min, TFT_GREEN);
    
    // ponteiro das horas
    int x_hour = 120 + 40 * sin(seconds / 720);
    int y_hour = 120 - 40 * cos(seconds / 720);
    tft.drawLine(120, 120, x_hour, y_hour, TFT_BLUE);
    
    lastUpdate = millis();
  }
  
  delay(10);
}