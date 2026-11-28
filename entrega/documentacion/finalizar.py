import json,pathlib,subprocess,sys
p=pathlib.Path(__file__).parent
cases=json.loads((p/'casos.json').read_text(encoding='utf-8'))
cases=[x for x in cases if x['id'] not in ['PF-13','PF-14']]
cases.extend([
{'id':'PF-13','nombre':'Notificaciones de higiene y ánimo bajos','inicial':'Necesidades bajas; notificaciones permitidas. Evidencia aportada por el alumno con fecha visible 27 de noviembre.','pasos':'En la ejecución documentada por el alumno, abrir el panel de notificaciones después de que disminuyan las necesidades. Revisar los avisos de ProyectoJuego.','esperado':'Mostrar un aviso contextual de higiene y otro de ánimo, con una acción de cuidado sugerida.','obtenido':'Se observan «Dexter necesita un baño» y «Dexter está aburrido», con valor mostrado 25/100 e instrucciones de ducha y minijuego. La regla usa valor <25, mientras el mensaje redondea con Math.round: un valor como 24.6 puede aparecer como 25. La captura no permite conocer el decimal exacto.','estado':'Exitosa: avisos visibles en evidencia del alumno','imagen':'aviso_necesidades.png','leyenda':'Captura aportada por el alumno, 27 de noviembre; acredita dos avisos de necesidades.'},
{'id':'PF-14','nombre':'Notificación de robot reconstruido','inicial':'Robo Dexo 3000 con reparación completada. Evidencia histórica aportada por el alumno, fechada 25 de noviembre.','pasos':'Tras finalizar la reconstrucción en la ejecución mostrada por el alumno, abrir el panel de notificaciones y consultar el mensaje del juego.','esperado':'Avisar que el robot está listo para volver a defender la ciudad.','obtenido':'Aparece «¡Robo Dexo 3000 está listo!» y el mensaje de que la computadora terminó de reconstruirlo. Esta es evidencia del 25/11, revisada el 27/11; no se presenta como una reparación ejecutada de nuevo hoy.','estado':'Exitosa: evidencia histórica aportada','imagen':'aviso_robot.png','leyenda':'Captura aportada por el alumno; fecha visible 25 de noviembre, 5:58.'}])
(p/'casos.json').write_text(json.dumps(cases,ensure_ascii=False,indent=2),encoding='utf-8')
f=p/'generar_documentos.py';s=f.read_text(encoding='utf-8')
s=s.replace('siete capturas adicionales','nueve capturas adicionales')
s=s.replace('emisión visible en Android no se presume solo por la prueba de lógica.','las capturas aportadas por el alumno acreditan avisos de necesidades y robot reparado (PF-13/PF-14).')
f.write_text(s,encoding='utf-8')
subprocess.run([sys.executable,str(f)],check=True)
sys.path.insert(0,str(p/'.deps'))
import pymupdf
for name in ['Documentacion_tecnica_ProyectoJuego','Pruebas_funcionamiento_ProyectoJuego']:
 d=pymupdf.open(p/(name+'.pdf'));print(name,len(d),'paginas')
 text=''.join(pg.get_text() for pg in d)
 assert 'Juan José Lara Rodríguez' in text and 'Victor Ricardo Vargas Avila' in text
 assert 'Evidencia pendiente' not in text
 if 'Pruebas' in name:assert all('PF-'+str(i).zfill(2) in text for i in range(1,15))
 for i in [0,min(8,len(d)-1),len(d)-1]:d[i].get_pixmap(matrix=pymupdf.Matrix(1.2,1.2)).save(p/'evidencias'/(name+f'_revision_{i}.png'))
uploads={'uploads':[{'local_path':str((p/(stem+ext)).resolve()),'purpose':'create_library_file','library_artifact_type':'report'} for stem in ['Documentacion_tecnica_ProyectoJuego','Pruebas_funcionamiento_ProyectoJuego'] for ext in ['.pdf','.docx']]}
(p/'.transfer/upload.json').write_text(json.dumps(uploads),encoding='utf-8')
