import '../styles/components/ListComponent.css';
import { convertTo12HourFormat } from '../utils/time';

interface TimeListProps {
    movieLength: number;
    takenTimes: string[];
    selectedDate: string;
    setSelectedDate: (date: string) => void;
    selectedTime: string | null;
    setSelectedTime: (time: string | null) => void;
}

export default function TimeList(props: TimeListProps) {
    const {movieLength, takenTimes, selectedTime, setSelectedTime, selectedDate, setSelectedDate} = props;
    const bufferMinutes = 15;
    
    function generateShowtimes(
        opening: string,
        closing: string,
        movieMinutes: number,
        bufferMinutes: number
    ): string[] {
        const result: string[] = [];

        let current = new Date(`1970-01-01T${opening}:00`);
        const end = new Date(`1970-01-01T${closing}:00`);

        const block = (movieMinutes + bufferMinutes) * 60 * 1000;

        while (true) {
            const movieEnd = new Date(current.getTime() + movieMinutes * 60000);

            if (movieEnd > end) break;

            result.push(current.toTimeString().slice(0, 5));

            current = new Date(current.getTime() + block);
        }

        return result;
    }

    function isTimeAvailable(candidateTime: string): boolean {
        const candidateDateTimeISO = formatDateTimeISO(selectedDate, candidateTime);
        const candidateStart = new Date(candidateDateTimeISO).getTime();
        const candidateEnd = candidateStart + (movieLength * 60 * 1000);

        return !takenTimes.some(takenTime => {
            const takenStart = new Date(takenTime).getTime();
            const takenEnd = takenStart + ((movieLength + bufferMinutes) * 60 * 1000);

            return candidateStart < takenEnd && candidateEnd > takenStart;
        });
    }

    function formatDateTimeISO(date: string, time: string): string {
        return `${date}T${time}:00`;
    }

    const showtimes = generateShowtimes('10:00', '23:00', movieLength, bufferMinutes).filter(isTimeAvailable);

    return (
        <div className="flex-vertical">
            <h1>Select Time</h1>
            <input 
                className='date-input' 
                type="date"
                style={{marginBottom: '1rem'}} 
                value={selectedDate} 
                onChange={e => setSelectedDate(e.target.value)} />
            <div className="list-container flex-horizontal">
                {showtimes.length === 0 ? (
                    <p>No available showtimes.</p>
                ) : (
                    showtimes.map(time => {
                        const dateTimeISO = formatDateTimeISO(selectedDate, time);
                        return (
                            <div key={time} 
                                className={`list-card ${selectedTime === dateTimeISO ? 'selected' : ''}`} 
                                onClick={() => setSelectedTime(dateTimeISO === selectedTime ? null : dateTimeISO)}>
                                {convertTo12HourFormat(time)}
                            </div>
                        );
                    })
                )}
            </div>
        </div>
    )
}