package com.actividad.proyectojuego;

// Dibuja la imagen de un artículo de la tienda.
import android.graphics.*;

/** Siluetas individuales en una cuadrícula de ocho píxeles. */
final class IconoArticulo {
 static boolean dibujar(Canvas c,String id,RectF d,Paint p){
  String diseño;int color;
  switch(id){
   case "servo_dexo": diseño="..aa..../.abbbba./abccccba/abcc..ba/abccccba/.abbbba./..adda../..adda.."; color=0xFF6da4ae; break;
   case "terrario_timmy": diseño="aaaaaaaa/abbbbbba/ab....ba/ab..c.ba/ab.cc.ba/abdddcba/aaaaaaaa/.aa..aa."; color=0xFFb37b4b; break;
   case "madera": diseño=".....aa./...abba./.abbbcca/abbbcca./abccca../accca.../.aaa..../........"; color=0xFF79849d; break;
   case "carroceria_oso": diseño="..aa.aa./.abbabba/.abccba./abbccbaa/abbbbbba/aadddcca/.acca.ca/..aa..aa"; color=0xFFeeb844; break;
   case "alas_nave": diseño=".......a/.....aba/...abbba/.abbbcca/abbccca./accdda../addaa.../aaa....."; color=0xFFcb745a; break;
   case "arnes_ave": diseño=".aa..aa./.ab..ba./.abaaba./..acca../..adda../.abaaba./.ab..ba./.aa..aa."; color=0xFFe5a640; break;
   case "pico_loro": diseño="..aaaa../.abbbbaa/abbbccca/abcccca./aaacca../...aa.../.adda.../.aaaa..."; color=0xFFac8c67; break;
   case "sombrero_robot": diseño="..aaaa../..abba../.abccba./.abbbba./.adddda./aabbbbaa/.aaaaaa./........"; color=0xFF7996ab; break;
   case "mano_robot": diseño="..a.a.a./.abababa/.abababa/..bbbbb./abbbccb./.abccba./..abba../..adda.."; color=0xFFa68cbf; break;
   case "casco_facial": diseño="..aaaa../.abbbba./abbbbbba/acccccca/.ad..da./.abccba./..abba../..aaaa.."; color=0xFFc88262; break;
   case "cojin_monkey": diseño="......../..aaaa../.abccbaa/abccccba/abbbbbba/.adddda./..aaaa../........"; color=0xFFa8b9bc; break;
   case "casco_2000": diseño="...aa.../..abba../.abccba./abccccba/abbbbdba/aaddddaa/.a....a./........"; color=0xFF548cdb; break;
   case "nucleo_3000": diseño="...aa.../..acca../.abccba./abccccba/adccccda/.adddda./..adda../...aa..."; color=0xFFd49c59; break;
   case "reloj_temporal": diseño="..aaaa../.abbcba./abbbcbba/abbbddba/abbbbbba/.abbbba./..aaaa../..adda.."; color=0xFF8cd174; break;
   case "anillo_proto": diseño="..aaaa../.abccba./abc..cba/ab....ba/ac....ca/abc..cba/.abccba./..aaaa.."; color=0xFF8095c1; break;
   case "estabilizador_proto": diseño="..a..a../..b..b../..b..b../.abccba./.adddda./.abccba./..adda../.aaaaaa."; color=0xFF74be77; break;
   case "celda_proto": diseño="...aa.../..abba../.abccba./.abcdda./.abddba./.abccba./.abbbba./..aaaa.."; color=0xFF7d91cf; break;
   case "proyector_dream": diseño=".....aa./.aaaacba/abbbccba/abbdccba/abbbacba/.aaaaaa./..a.a.../.aa.aa.."; color=0xFF9b8cce; break;
   case "cupula_dream": diseño="...aa.../..acca../.abccba./.abccba./abcccbba/abbbbbba/adddddda/.aaaaaa."; color=0xFFb275d8; break;
   case "cristal_dream": diseño="....a.../...aba../..abcba./.abccba./.abccba./.abcba../..aba.../..aa...."; color=0xFF96cbd2; break;
   case "camara_clone": diseño="..aaaa../.abccba./.ac..ca./.acddca./.acddca./.ac..ca./.abccba./..aaaa.."; color=0xFFdb9464; break;
   case "bobina_clone": diseño="..aaaa../.adddda./..acca../.abbbba./..acca../.abbbba./..acca../.adddda."; color=0xFF9fcac1; break;
   case "gel_clone": diseño="...aa.../...ba.../..abba../..abba../.abccba./abccbbba/abbbbbba/.aaaaaa."; color=0xFF6da4ae; break;
   case "esencia": diseño="...aa.../..adda../...ba.../..acca../.abccba./.abbbba./.adddda./..aaaa.."; color=0xFFb37b4b; break;
   case "vitaminas": diseño="..a...../.aba..a./.aca.aba/.aba.aca/..a..aba/...a..a./..aba.../...a...."; color=0xFF79849d; break;
   case "poster": diseño="aaaaaaa./abbbbbba/abcbbcba/abbdcbba/abccbbba/abbbbcba/abbbbbba/aaaaaaaa"; color=0xFFeeb844; break;
   case "pantalla": diseño="aaaaaaaa/abccccba/abcbccba/abccbcba/abccccba/aaaaaaaa/...aa.../..aaaa.."; color=0xFFcb745a; break;
   case "matraces": diseño=".aa..aa./.bc..cb./.bc..cb./.bc..cb./abcaacba/abdaacda/abdaacda/aaa.aaaa"; color=0xFFe5a640; break;
   case "microscopio": diseño="....aa../...abba./..adda../.acca.ba/..a..aba/...abba./.aaaa.../aaaaaaaa"; color=0xFFac8c67; break;
   case "robot": diseño="...aa.../.aaaaaa./.abccba./.abbbba./..aaaa../aabddbba/..abba../.aa..aa."; color=0xFF7996ab; break;
   case "reactor": diseño="..aaaa../.abbbba./.accdca./.acddca./.adccca./.accdca./.abbbba./aaaaaaaa"; color=0xFFa68cbf; break;
   case "poster_planetas": diseño="aaaaaaaa/abbbbbba/abdbbbba/abddbcba/abdbbbba/abbbcbba/abbbbbba/aaaaaaaa"; color=0xFF3d4f8a; break;
   case "pizarra": diseño="dddddddd/dbbbbbbd/dbccbcbd/dbbbbbbd/dbcccbbd/dbbbbcbd/dbbbbbbd/dddddddd"; color=0xFF2f6b54; break;
   case "lampara_lava": diseño="...aa.../..abba../..bddb../..bbbb../..bbdb../..bdbb../.aaaaaa./.adddda."; color=0xFFa66ddf; break;
   case "maqueta_cohete": diseño="...aa.../..acca../..acca../..abca../..acca../.bacca.b/.ba..ab./..dddd.."; color=0xFFe45f66; break;
   case "puf": diseño="......../..aaaa../.abbbba./abdbbbba/abbbbdba/abbdbbba/.abbbba./..aaaa.."; color=0xFF5aabee; break;
   case "telescopio": diseño="......ab/.....abc/....abb./...abb../..abb.../...aa.../..a..a../.a....a."; color=0xFF5aabee; break;
   case "movil_planetas": diseño="...aa.../aaaaaaaa/.a..a..a/.a..a..a/bb..a..d/bb.ccc.d/...ccc../...ccc.."; color=0xFFe45f66; break;
   case "avion_colgante": diseño="...a..../...a..../.bbbbb../aacccccb/.ccccccb/..bbbbb./...a..../........"; color=0xFFe45f66; break;
   case "hormiguero": diseño="bbbbbbbb/aaaaaaaa/acccccca/addaddda/adaaadda/addddada/adaddda./aaaaaaaa"; color=0xFF7bc87a; break;
   case "trofeo": diseño="dd.dd.dd/d.dddd.d/d.dccd.d/.dddddd./..dddd../...dd.../..abba../.aaaaaa."; color=0xFF834847; break;
   case "alfombra_atomo": diseño="......../.bbbbbb./bbccccbb/bcbddbcb/bcbddbcb/bbccccbb/.bbbbbb./........"; color=0xFF3c7dc8; break;
   case "alfombra_galaxia": diseño="......../.aaaaaa./aabbbdaa/abcccbba/aabcccba/adbbbbaa/.aaaaaa./........"; color=0xFF8e5fb8; break;
   default:return false;
  }
  int x=0,y=0;
  for(int i=0;i<diseño.length();i++){
   char pixel=diseño.charAt(i);
   if(pixel=='/'){x=0;y++;continue;}
   if(pixel!='.'){
    p.setColor(pixel=='a'?0xFF263549:pixel=='b'?color:pixel=='c'?0xFFCAF1E8:0xFFE1B774);
    c.drawRect(d.left+x*d.width()/8,d.top+y*d.height()/8,d.left+(x+1)*d.width()/8,d.top+(y+1)*d.height()/8,p);
   }
   x++;
  }
  p.setColor(0xFFFFFFFF);return true;
 }
}
