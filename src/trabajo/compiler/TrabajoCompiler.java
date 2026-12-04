package trabajo.compiler;

import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintStream;

import trabajo.afd.Automata;
import trabajo.afd.GeneradorDeCodigo;
import trabajo.ast.Fichero;
import trabajo.ast.TrabajoHeaderParser;


public class TrabajoCompiler {
	/**
	 * Punto de entrada de la aplicación
	 * @param args
	 */
	public static void main(String[] args) 
	{
		String path = (args.length == 0 ? System.getProperty("user.dir") : args[0]);
		File workingdir = new File(path);
		
		try
		{
			File mainfile = new File(workingdir, "input.txt");
			TrabajoHeaderParser parser = new TrabajoHeaderParser(mainfile);
			Fichero f = parser.parse(mainfile);
			if(f.valido())
			{
				Automata at = new Automata(f);
				at.crearAutomata();
				
				GeneradorDeCodigo gen = new GeneradorDeCodigo(f.getId(), at.getConjEstados());
				String output = gen.generar();
				
				printOutput(workingdir,output);
			}
		} 
		catch(Error err) 
		{
			printError(workingdir, err);
			printOutput(workingdir,"Ejecución incorrecta");

		}
		catch(Exception ex) 
		{
			printError(workingdir, ex);
			printOutput(workingdir,"Ejecución incorrecta");
		}		
	}
	
	/**
	 * Genera el fichero de error
	 * @param workingdir Directorio de trabajo
	 * @param e Error a mostrar
	 */
	private static void printError(File workingdir, Throwable e) 
	{
		try 
		{
			FileOutputStream errorfile =  new FileOutputStream(new File(workingdir, "Errors.txt"));
			PrintStream errorStream = new PrintStream(errorfile);
			errorStream.println("[1 error found:");
			errorStream.println(e.toString());
			errorStream.close();
		}
		catch(Exception ex)
		{
		}
	}
	
	/**
	 * Genera el fichero de salida
	 * @param workingdir Directorio de trabajo
	 * @param e Error a mostrar
	 */
	private static void printOutput(File workingdir, String msg) 
	{
		try 
		{
			FileOutputStream outputfile =  new FileOutputStream(new File(workingdir, "Output.java"));
			PrintStream stream = new PrintStream(outputfile);
			stream.println(msg);
			stream.close();
		}
		catch(Exception ex)
		{
		}
	}

}