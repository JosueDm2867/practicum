import React from 'react';
import { Link } from 'react-router-dom';
export default function FormMeta(){return <section className="space-y-4"><h1 className="text-xl font-bold">Metas y seguimiento</h1><p>Las metas históricas se conservan en modo consulta. Registra la programación en el módulo de origen y el resultado en Metas.</p><Link to="/metas" className="text-blue-800 underline">Volver a metas</Link></section>;}
